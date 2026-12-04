package com.alif.app.ml.model

import com.alif.app.core.domain.repository.ContentItem
import com.alif.app.core.domain.repository.InstalledFile
import com.alif.app.testing.ModelTestRig
import com.alif.app.testing.ServedFile
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.utils.io.ByteChannel
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okio.Path.Companion.toPath
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The model download end to end: fake HTTP server, fake disk, real planner/downloader/installer/repository. */
@OptIn(ExperimentalCoroutinesApi::class)
class ModelRepositoryImplTest {

    private fun TestScope.rig() = ModelTestRig(this)

    /** A server that serves whole files and honours `Range` with 206. */
    private fun ModelTestRig.serveFiles(vararg files: ServedFile, honourRange: Boolean = true) {
        serve = { request -> respondFile(files.single { it.url == request.url.toString() }, request, honourRange) }
    }

    private fun MockRequestHandleScope.respondFile(file: ServedFile, request: HttpRequestData, honourRange: Boolean): HttpResponseData {
        val from = request.headers[HttpHeaders.Range]?.removePrefix("bytes=")?.removeSuffix("-")?.toInt()
        if (from == null || !honourRange) return respond(file.bytes, HttpStatusCode.OK, headersOf(HttpHeaders.ContentLength, "${file.bytes.size}"))
        val rest = file.bytes.copyOfRange(from, file.bytes.size)
        return respond(rest, HttpStatusCode.PartialContent, headersOf(HttpHeaders.ContentRange, "bytes $from-${file.bytes.size - 1}/${file.bytes.size}"))
    }

    private fun ModelTestRig.writePart(file: ServedFile, bytes: ByteArray, version: String = file.version) {
        val name = file.url.substringAfterLast('/')
        fs.createDirectories(store.tmp)
        fs.write(store.part(name)) { write(bytes) }
        fs.write(store.partVersion(name)) { writeUtf8(version) }
    }

    private fun ModelTestRig.installedBytes(item: ContentItem, file: ServedFile): ByteArray =
        fs.read(store.installed(file.version, item.fileName)) { readByteArray() }

    /** The fake server answers on Ktor's own threads, so wait for the state rather than for idle. */
    private suspend fun ModelTestRig.ensure(confirmed: Boolean = false) {
        repo.ensureModel(confirmed)
        settle()
    }

    private suspend fun ModelTestRig.settle(): ModelState = repo.state.first { !it.isBusy }

    private suspend fun waitUntil(condition: () -> Boolean) = withContext(Dispatchers.Default) {
        withTimeout(WAIT_MS) { while (!condition()) delay(POLL_MS) }
    }

    private companion object {
        const val WAIT_MS = 5_000L
        const val POLL_MS = 10L
    }

    @Test fun alreadyInstalledFilesAreReadyWithoutAnyRequest() = runTest {
        val rig = rig()
        rig.publish()
        val installed = listOf(ContentItem.MODEL_META to rig.meta, ContentItem.SCORER to rig.scorer, ContentItem.MODEL to rig.model).map { (item, file) ->
            val path = rig.store.installed(file.version, item.fileName)
            rig.fs.createDirectories(requireNotNull(path.parent))
            rig.fs.write(path) { write(file.bytes) }
            InstalledFile(item, file.version, path.toString())
        }
        rig.manifests.saveInstalled(installed)
        rig.ensure()

        assertEquals(ModelState.Ready(installed[2].path, installed[0].path, installed[1].path), rig.repo.state.value)
        assertTrue(rig.requests.isEmpty())
    }

    @Test fun anInstalledFileWithTheWrongSizeIsDownloadedAgain() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        val path = rig.store.installed(rig.model.version, ContentItem.MODEL.fileName)
        rig.fs.createDirectories(requireNotNull(path.parent))
        rig.fs.write(path) { writeUtf8("cut off") }
        rig.manifests.saveInstalled(listOf(InstalledFile(ContentItem.MODEL, rig.model.version, path.toString())))
        rig.serveFiles(rig.model)
        rig.ensure()

        assertEquals(1, rig.requests.size)
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
    }

    @Test fun firstDownloadFetchesMetaThenScorerThenModelAndRecordsThemInRoom() = runTest {
        val rig = rig()
        rig.publish()
        rig.serveFiles(rig.meta, rig.scorer, rig.model)
        rig.ensure()

        assertEquals(listOf(rig.meta.url, rig.scorer.url, rig.model.url), rig.requests.map { it.url.toString() })
        val ready = assertIs<ModelState.Ready>(rig.repo.state.value)
        assertEquals(rig.store.installed(rig.model.version, ContentItem.MODEL.fileName).toString(), ready.modelPath)
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
        assertEquals(rig.model.version, rig.manifests.installed(ContentItem.MODEL)?.version)
        assertEquals(ready.scorerPath, rig.manifests.installed(ContentItem.SCORER)?.path)
        assertFalse(rig.fs.exists(rig.store.part(ContentItem.MODEL.fileName)))
    }

    @Test fun resumeSendsRangeAndAppendsThe206Body() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        val half = rig.model.bytes.size / 2
        rig.writePart(rig.model, rig.model.bytes.copyOf(half))
        rig.serveFiles(rig.model)
        rig.ensure()

        assertEquals("bytes=$half-", rig.requests.single().headers[HttpHeaders.Range])
        assertIs<ModelState.Ready>(rig.repo.state.value)
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
    }

    @Test fun serverIgnoringRangeWith200RestartsFromZero() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.writePart(rig.model, ByteArray(1_000) { 'X'.code.toByte() })
        rig.serveFiles(rig.model, honourRange = false)
        rig.ensure()

        assertEquals("bytes=1000-", rig.requests.single().headers[HttpHeaders.Range])
        assertIs<ModelState.Ready>(rig.repo.state.value)
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
    }

    @Test fun checksumMismatchDownloadsOnceMoreThenFails() = runTest {
        val rig = rig()
        rig.publish(model = rig.model.toManifestItem(sha = "0".repeat(64)), meta = null, scorer = null)
        rig.serveFiles(rig.model)
        rig.ensure()

        assertEquals(2, rig.requestsFor(rig.model).size)
        assertEquals(ModelState.Failed(ModelFailure.CHECKSUM, canRetry = true), rig.repo.state.value)
        assertFalse(rig.fs.exists(rig.store.part(ContentItem.MODEL.fileName)))
        assertNull(rig.manifests.installed(ContentItem.MODEL))
    }

    @Test fun newManifestVersionDeletesTheOldPartAndStartsFromZero() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.writePart(rig.model, rig.model.bytes.copyOf(5_000), version = "alif-phoneme-1.0.0")
        rig.serveFiles(rig.model)
        rig.ensure()

        assertNull(rig.requests.single().headers[HttpHeaders.Range])
        assertIs<ModelState.Ready>(rig.repo.state.value)
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
    }

    @Test fun debugSwitchNoModelUrlUsesTheModelAlreadyOnThePhone() = runTest {
        val rig = rig()
        rig.publish(model = rig.model.toManifestItem().copy(url = null), meta = null, scorer = null)
        val local = rig.localModel.model.toString().toPath()
        rig.fs.createDirectories(requireNotNull(local.parent))
        rig.fs.write(local) { writeUtf8("onnx") }
        rig.ensure()

        assertEquals(ModelState.Ready(local.toString(), metaPath = null, scorerPath = null), rig.repo.state.value)
        assertTrue(rig.requests.isEmpty())
    }

    @Test fun debugSwitchWithoutALocalModelSaysItIsNotHosted() = runTest {
        val rig = rig()
        rig.publish(model = rig.model.toManifestItem().copy(url = ""), meta = null, scorer = null)
        rig.ensure()
        assertEquals(ModelState.Failed(ModelFailure.NOT_HOSTED, canRetry = true), rig.repo.state.value)
    }

    @Test fun noManifestYetIsFetchedOnceBeforeDeciding() = runTest {
        val rig = rig()
        rig.ensure()
        assertEquals(1, rig.contentRefreshes)
        assertEquals(ModelState.Failed(ModelFailure.NOT_HOSTED, canRetry = true), rig.repo.state.value)
    }

    @Test fun offlineFailsWithRetryAndMakesNoRequest() = runTest {
        val rig = rig()
        rig.publish()
        rig.conditions.online = false
        rig.ensure()
        assertEquals(ModelState.Failed(ModelFailure.OFFLINE, canRetry = true), rig.repo.state.value)
        assertTrue(rig.requests.isEmpty())
    }

    @Test fun lessThan120PercentFreeSpaceFails() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.conditions.freeBytes = rig.model.bytes.size * 11L / 10
        rig.ensure()
        assertEquals(ModelState.Failed(ModelFailure.STORAGE, canRetry = true), rig.repo.state.value)
    }

    @Test fun mobileDataAsksFirstAndDownloadsOnceConfirmed() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.conditions.unmetered = false
        rig.serveFiles(rig.model)
        rig.ensure()
        assertEquals(ModelState.NeedsConfirmation(rig.model.bytes.size.toLong(), onCellular = true), rig.repo.state.value)
        assertTrue(rig.requests.isEmpty())

        rig.ensure(confirmed = true)
        assertIs<ModelState.Ready>(rig.repo.state.value)
    }

    @Test fun networkErrorsAreRetriedThreeTimesThenFail() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.serve = { respondError(HttpStatusCode.ServiceUnavailable) }
        rig.ensure()
        assertEquals(4, rig.requests.size)
        assertEquals(ModelState.Failed(ModelFailure.NETWORK, canRetry = true), rig.repo.state.value)
    }

    @Test fun cancelKeepsThePartAndRetryResumesIt() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        val half = rig.model.bytes.size / 2
        val part = rig.store.part(ContentItem.MODEL.fileName)
        val body = ByteChannel()
        launch { body.writeFully(rig.model.bytes, 0, half); body.flush() }
        rig.serve = { respond(body, HttpStatusCode.OK) }
        rig.repo.ensureModel()
        rig.repo.state.first { it is ModelState.Downloading && it.bytesDone == half.toLong() }

        rig.repo.cancel()
        assertEquals(ModelState.Failed(ModelFailure.CANCELLED, canRetry = true), rig.repo.state.value)
        waitUntil { rig.fs.metadataOrNull(part)?.size == half.toLong() }

        rig.serveFiles(rig.model)
        rig.repo.retry()
        assertIs<ModelState.Ready>(rig.settle())
        assertEquals("bytes=$half-", rig.requests.last().headers[HttpHeaders.Range])
        assertContentEquals(rig.model.bytes, rig.installedBytes(ContentItem.MODEL, rig.model))
    }

    @Test fun installingANewVersionDeletesOldVersionFolders() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.serveFiles(rig.model)
        rig.ensure()
        val oldFolder = rig.store.installed(rig.model.version, ContentItem.MODEL.fileName).parent

        val newer = ServedFile(rig.model.url.replace("c1", "c2"), "alif-phoneme-1.2.0", rig.model.bytes.reversedArray())
        rig.publish(model = newer.toManifestItem(), meta = null, scorer = null)
        rig.serveFiles(newer)
        rig.ensure()

        assertEquals(newer.version, rig.manifests.installed(ContentItem.MODEL)?.version)
        assertFalse(rig.fs.exists(requireNotNull(oldFolder)))
    }

    @Test fun aFolderWithAnOpenOnnxSessionIsKept() = runTest {
        val rig = rig()
        rig.publish(meta = null, scorer = null)
        rig.serveFiles(rig.model)
        rig.ensure()
        val ready = assertIs<ModelState.Ready>(rig.repo.state.value)
        rig.sessions.session(ready.modelPath)

        val newer = ServedFile(rig.model.url.replace("c1", "c2"), "alif-phoneme-1.2.0", rig.model.bytes.reversedArray())
        rig.publish(model = newer.toManifestItem(), meta = null, scorer = null)
        rig.serveFiles(newer)
        rig.ensure()

        assertTrue(rig.fs.exists(ready.modelPath.toPath()))
    }
}
