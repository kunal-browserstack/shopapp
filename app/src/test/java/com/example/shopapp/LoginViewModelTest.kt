package com.example.shopapp

import com.example.shopapp.ui.login.LoginViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginViewModelTest {

    @Test
    fun submit_blankEmail_fails() {
        val vm = LoginViewModel()
        vm.onPasswordChange("secret")
        assertFalse(vm.submit())
        assertEquals("Email is required", vm.uiState.value.emailError)
    }

    @Test
    fun submit_malformedEmail_fails() {
        val vm = LoginViewModel()
        vm.onEmailChange("notanemail")
        vm.onPasswordChange("secret")
        assertFalse(vm.submit())
        assertEquals("Enter a valid email", vm.uiState.value.emailError)
    }

    @Test
    fun submit_blankPassword_fails() {
        val vm = LoginViewModel()
        vm.onEmailChange("a@b.com")
        assertFalse(vm.submit())
        assertEquals("Password is required", vm.uiState.value.passwordError)
    }

    @Test
    fun submit_validCredentials_passes() {
        val vm = LoginViewModel()
        vm.onEmailChange("a@b.com")
        vm.onPasswordChange("secret")
        assertTrue(vm.submit())
        assertNull(vm.uiState.value.emailError)
        assertNull(vm.uiState.value.passwordError)
    }
}
