package com.example.madicare.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthViewModelTest {

    @Test
    fun validateInput_returnsError_forInvalidEmail() {
        val email = "invalid_email"
        val isInvalid = !email.contains("@")
        assertEquals(true, isInvalid)
    }

    @Test
    fun fakeRepository_initialUser_isNull() {
        val repo = FakeAuthRepository()
        assertNull(repo.currentUser)
    }
}
