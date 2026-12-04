package com.alif.app.core.common

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

/** Lives as long as the app: for app-wide state such as the signed-in user. Never `GlobalScope`. */
class AppScope(dispatchers: DispatcherProvider) : CoroutineScope by CoroutineScope(SupervisorJob() + dispatchers.default)
