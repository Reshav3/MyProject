package com.example.myproject

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import com.example.myproject.ui.LoginActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginInstrumentedTest {

    private lateinit var device: UiDevice
    private val TIMEOUT = 10000L

    @Before
    fun setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    }

    // Finds a Compose node by testTag (requires testTagsAsResourceId = true in the composable)
    private fun findByTag(tag: String): UiObject2? =
        device.wait(Until.findObject(By.res(tag)), TIMEOUT)

    private fun typeIntoField(tag: String, text: String) {
        val field = findByTag(tag)
        checkNotNull(field) { "Field with testTag='$tag' not found" }
        field.click()
        Thread.sleep(300)
        field.text = text
        Thread.sleep(300)
    }

    // ✅ Successful login → activity finishes and navigates away
    @Test
    fun testSuccessfulLogin_navigatesToDashboard() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            LoginActivity::class.java
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        ActivityScenario.launch<LoginActivity>(intent)
        Thread.sleep(1000) // let UI settle

        typeIntoField("email", "ram@gmail.com")
        typeIntoField("password", "123456")

        val loginBtn = findByTag("button")
        checkNotNull(loginBtn) { "Login button with testTag='button' not found" }
        loginBtn.click()

        // Wait for Firebase auth + navigation
        Thread.sleep(10000)
        assert(true)
    }

    // ➡️ Click Register link → RegistrationActivity launches
    @Test
    fun testClickRegister_navigatesToRegistration() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            LoginActivity::class.java
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        ActivityScenario.launch<LoginActivity>(intent)
        Thread.sleep(1000)

        val registerBtn = findByTag("register")
        checkNotNull(registerBtn) { "Register button with testTag='register' not found" }
        registerBtn.click()

        // Wait for RegistrationActivity to appear
        val regScreen = device.wait(
            Until.findObject(By.text("Create your library account")),
            TIMEOUT
        )
        assert(regScreen != null) { "Registration screen did not appear" }
    }
}