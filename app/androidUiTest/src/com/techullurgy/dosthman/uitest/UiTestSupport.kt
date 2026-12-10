package com.techullurgy.dosthman.uitest

import android.widget.EditText
import androidx.test.uiautomator.UiAutomatorTestScope
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.isClass
import androidx.test.uiautomator.textAsString
import androidx.test.uiautomator.uiAutomator

internal const val APP_PACKAGE = "com.techullurgy.dosthman"

/** Window width (dp) from which the app switches to the desktop/tablet layout. */
private const val EXPANDED_WIDTH_DP = 840

/**
 * Runs [block] against a freshly started app: its data is cleared first (so requests saved by earlier
 * tests don't leak in) and the splash is waited out by [UiAutomatorTestScope.startApp].
 */
internal fun uiTest(block: UiAutomatorTestScope.() -> Unit) = uiAutomator {
    device.executeShellCommand("pm clear $APP_PACKAGE")
    startApp(APP_PACKAGE)
    try {
        block()
    } finally {
        device.executeShellCommand("am force-stop $APP_PACKAGE")
    }
}

/** True on tablets / desktops, where the sidebar and the tab bar are permanently visible. */
internal fun UiAutomatorTestScope.isExpandedLayout(): Boolean {
    val density = instrumentation.targetContext.resources.displayMetrics.density
    return device.displayWidth / density >= EXPANDED_WIDTH_DP
}

internal fun UiAutomatorTestScope.element(text: String): UiObject2 =
    onElement { textAsString() == text }

internal fun UiAutomatorTestScope.elementOrNull(text: String): UiObject2? =
    onElementOrNull { textAsString() == text }

internal fun UiAutomatorTestScope.click(text: String) = element(text).click()

/** The request URL field (the only editable text field on a fresh request). */
internal fun UiAutomatorTestScope.urlField(): UiObject2 =
    onElement { isClass(EditText::class.java) && isEditable }

internal fun UiAutomatorTestScope.openNewRequest() {
    click("New Request")
    // The URL bar appears once the request tab is created.
    element("Send")
}
