package com.techullurgy.dosthman.uitest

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
            // The hamburger sits under the status bar (the app draws edge to edge), so the system
            // swallows taps on it. Drag the main layer open instead, away from the back-gesture edge.
            val w = device.displayWidth
            val h = device.displayHeight
            device.swipe(w / 10 * 2, h / 2, w / 10 * 8, h / 2, 30)
            waitForStableInActiveWindow()
        }
        element("OPENED TABS · 1")
    }
}
