package com.alif.app.core.data.remote

import dev.gitlive.firebase.storage.Data

/** GitLive's upload payload wraps a platform type (`ByteArray` on Android, `NSData` on iOS). */
expect fun ByteArray.toStorageData(): Data
