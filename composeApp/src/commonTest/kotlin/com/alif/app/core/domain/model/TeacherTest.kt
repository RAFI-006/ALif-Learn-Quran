package com.alif.app.core.domain.model

import kotlin.test.Test
import kotlin.test.assertEquals

class TeacherTest {
    @Test fun boysGetKhurram() = assertEquals(Teacher.KHURRAM, Teacher.forLearner(AddressAs.MALE))

    @Test fun girlsGetNoor() = assertEquals(Teacher.NOOR, Teacher.forLearner(AddressAs.FEMALE))

    @Test fun noAnswerKeepsTheDefault() {
        assertEquals(Teacher.Default, Teacher.forLearner(AddressAs.PREFER_NOT_TO_SAY))
        assertEquals(Teacher.Default, Teacher.forLearner(null))
    }
}
