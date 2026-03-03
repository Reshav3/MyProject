package com.example.myproject

import com.example.myproject.Repository.UserRepository
import com.example.myproject.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.*

class UserViewModelTest {

    // Mock FirebaseAuth so its constructor never touches Android internals
    private val mockAuth = mock<FirebaseAuth>()


    @Test
    fun login_success_test() {
        val repo = mock<UserRepository>()
        val viewModel = UserViewModel(repo, mockAuth)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(true, "Login success")
            null
        }.`when`(repo).login(eq("test@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""

        viewModel.loginUser("test@gmail.com", "123456") { success: Boolean, msg: String ->
            successResult = success
            messageResult = msg
        }

        assertTrue(successResult)
        assertEquals("Login success", messageResult)
        verify(repo).login(eq("test@gmail.com"), eq("123456"), any())
    }


    @Test
    fun login_failure_test() {
        val repo = mock<UserRepository>()
        val viewModel = UserViewModel(repo, mockAuth)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String) -> Unit>(2)
            callback(false, "Invalid credentials")
            null
        }.`when`(repo).login(eq("wrong@gmail.com"), eq("wrongpassword"), any())

        var successResult = false
        var messageResult = ""

        viewModel.loginUser("wrong@gmail.com", "wrongpassword") { success: Boolean, msg: String ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Invalid credentials", messageResult)
        verify(repo).login(eq("wrong@gmail.com"), eq("wrongpassword"), any())
    }


    @Test
    fun register_success_test() {
        val repo = mock<UserRepository>()
        val viewModel = UserViewModel(repo, mockAuth)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(true, "Registration successful", "user123")
            null
        }.`when`(repo).register(eq("newuser@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""
        var userIdResult = ""

        viewModel.registerUser("newuser@gmail.com", "123456") { success: Boolean, msg: String, userId: String ->
            successResult = success
            messageResult = msg
            userIdResult = userId
        }

        assertTrue(successResult)
        assertEquals("Registration successful", messageResult)
        assertEquals("user123", userIdResult)
        verify(repo).register(eq("newuser@gmail.com"), eq("123456"), any())
    }


    @Test
    fun register_failure_test() {
        val repo = mock<UserRepository>()
        val viewModel = UserViewModel(repo, mockAuth)

        doAnswer { invocation ->
            val callback = invocation.getArgument<(Boolean, String, String) -> Unit>(2)
            callback(false, "Email already exists", "")
            null
        }.`when`(repo).register(eq("existing@gmail.com"), eq("123456"), any())

        var successResult = false
        var messageResult = ""

        viewModel.registerUser("existing@gmail.com", "123456") { success: Boolean, msg: String, _: String ->
            successResult = success
            messageResult = msg
        }

        assertFalse(successResult)
        assertEquals("Email already exists", messageResult)
        verify(repo).register(eq("existing@gmail.com"), eq("123456"), any())
    }
}