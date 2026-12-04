package com.alif.app.core.data.session

import com.alif.app.core.domain.repository.AuthRepository
import com.alif.app.core.common.AppScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Rows written before sign-in use this uid; sign-in attaches them to the real uid. */
const val LOCAL_UID = "local"

/** Which user the Room rows belong to. Repositories re-query when it changes. */
interface UserIdProvider {
    val uid: StateFlow<String>
}

/** The signed-in Firebase uid, or [LOCAL_UID] when signed out. */
class AuthUserIdProvider(auth: AuthRepository, appScope: AppScope) : UserIdProvider {
    override val uid: StateFlow<String> = auth.currentUser
        .map { it?.uid ?: LOCAL_UID }
        .stateIn(appScope, SharingStarted.Eagerly, auth.currentUser.value?.uid ?: LOCAL_UID)
}
