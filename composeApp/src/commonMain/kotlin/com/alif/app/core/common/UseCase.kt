package com.alif.app.core.common

/** One public operation per use case (Single Responsibility). */
fun interface UseCase<in P, out R> {
    suspend operator fun invoke(params: P): R
}
