package com.alif.app.core.domain.model

/** The language Noor teaches in (brief: Arabic, English, Hindi, Indonesian, Bengali, Malayalam). */
enum class TeachingLanguage(val code: String) {
    ARABIC("ar"),
    ENGLISH("en"),
    HINDI("hi"),
    INDONESIAN("id"),
    BENGALI("bn"),
    MALAYALAM("ml");

    companion object {
        val Default = ENGLISH

        fun fromCode(code: String?): TeachingLanguage? = entries.firstOrNull { it.code == code }
    }
}
