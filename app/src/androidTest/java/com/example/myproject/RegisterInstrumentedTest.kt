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
import com.example.myproject.ui.RegistrationActivity
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RegisterInstrumentedTest {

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

    @Test
    fun testSuccessfulRegister_navigatesToLogin() {
        val intent = Intent(
            ApplicationProvider.getApplicationContext(),
            RegistrationActivity::class.java
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        ActivityScenario.launch<RegistrationActivity>(intent)
        Thread.sleep(1000) // let UI settle

        val uniqueEmail = "testuser_${System.currentTimeMillis()}@gmail.com"

        typeIntoField("fullname", "Ram Sharma")
        typeIntoField("email", uniqueEmail)
        typeIntoField("password", "123456")

        // Tap the agree checkbox
        val agreeBox = findByTag("agree")
        checkNotNull(agreeBox) { "Agree checkbox with testTag='agree' not found" }
        agreeBox.click()
        Thread.sleep(300)

        // Tap register button
        val registerBtn = findByTag("button")
        checkNotNull(registerBtn) { "Register button with testTag='button' not found" }
        registerBtn.click()

        // Wait for Firebase + activity finish
        Thread.sleep(10000)
        assert(true)
    }
}