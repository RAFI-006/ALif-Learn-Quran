package com.alif.app.core.ui.ext

import com.alif.app.core.domain.model.AgeGroup
import com.alif.app.core.domain.model.TeachingLanguage
import com.alif.app.resources.Res
import com.alif.app.resources.age_13_17
import com.alif.app.resources.age_18_24
import com.alif.app.resources.age_25_39
import com.alif.app.resources.age_40_59
import com.alif.app.resources.age_60_plus
import com.alif.app.resources.age_under_13
import com.alif.app.resources.common_prefer_not_to_say
import com.alif.app.resources.language_name_arabic
import com.alif.app.resources.language_name_bengali
import com.alif.app.resources.language_name_english
import com.alif.app.resources.language_name_hindi
import com.alif.app.resources.language_name_indonesian
import com.alif.app.resources.language_name_malayalam
import org.jetbrains.compose.resources.StringResource

/* Labels for the learner's profile answers, shared by onboarding and Profile. */

/** The language's name in the app's language ("English", "Hindi"…). */
val TeachingLanguage.displayName: StringResource
    get() = when (this) {
        TeachingLanguage.ARABIC -> Res.string.language_name_arabic
        TeachingLanguage.ENGLISH -> Res.string.language_name_english
        TeachingLanguage.HINDI -> Res.string.language_name_hindi
        TeachingLanguage.INDONESIAN -> Res.string.language_name_indonesian
        TeachingLanguage.BENGALI -> Res.string.language_name_bengali
        TeachingLanguage.MALAYALAM -> Res.string.language_name_malayalam
    }

/** "25–39", "60+", "Prefer not to say". */
val AgeGroup.label: StringResource
    get() = when (this) {
        AgeGroup.UNDER_13 -> Res.string.age_under_13
        AgeGroup.AGE_13_TO_17 -> Res.string.age_13_17
        AgeGroup.AGE_18_TO_24 -> Res.string.age_18_24
        AgeGroup.AGE_25_TO_39 -> Res.string.age_25_39
        AgeGroup.AGE_40_TO_59 -> Res.string.age_40_59
        AgeGroup.AGE_60_PLUS -> Res.string.age_60_plus
        AgeGroup.PREFER_NOT_TO_SAY -> Res.string.common_prefer_not_to_say
    }
