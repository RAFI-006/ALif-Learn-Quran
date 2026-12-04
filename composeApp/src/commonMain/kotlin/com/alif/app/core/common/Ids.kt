package com.alif.app.core.common

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** A new UUID v4 string, made on the phone (schema §2): the same id is used in Firestore. */
@OptIn(ExperimentalUuidApi::class)
fun newId(): String = Uuid.random().toString()
