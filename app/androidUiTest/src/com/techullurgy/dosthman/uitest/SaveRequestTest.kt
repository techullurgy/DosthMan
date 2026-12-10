package com.techullurgy.dosthman.uitest

import androidx.test.uiautomator.textAsString
import org.junit.Test
import org.junit.Assert.assertNotNull

class SaveRequestTest {
    @Test
    fun savedRequestSurvivesARestart() = uiTest {
        openNewRequest()

        urlField().setText("https://example.com/users")
        click("Save")
        // Saving is async; wait for the Save button to settle on the saved request.
        waitForStableInActiveWindow()

        // Restart the process: the draft is gone, the saved request must be listed.
        device.executeShellCommand("am force-stop $APP_PACKAGE")
        startApp(APP_PACKAGE)

        if (isExpandedLayout()) {
            element("1 saved")
        } else {
            // Phones list saved requests on the empty workspace.
            element("SAVED REQUESTS")
            assertNotNull(elementOrNull("https://example.com/users"))
        }
    }

    @Test
    fun sidebarListsTheOpenRequest() = uiTest {
        openNewRequest()

        if (!isExpandedLayout()) {
            // Open the drawer with the hamburger button.
            click("☰")
        }
        element("OPENED TABS · 1")
        onElement { textAsString()?.startsWith("Untitled Request") == true || textAsString() == "Untitled Request" }
    }
}
