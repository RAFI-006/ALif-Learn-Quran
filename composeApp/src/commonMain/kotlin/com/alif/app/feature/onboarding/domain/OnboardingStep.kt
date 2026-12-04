package com.alif.app.feature.onboarding.domain

/** The numbered onboarding steps ("STEP 1 OF 3"). The welcome page before them is not counted. */
enum class OnboardingStep {
    LANGUAGE,
    ADDRESS,
    AGE;

    val number: Int get() = ordinal + 1

    companion object {
        val count: Int get() = entries.size
    }
}
