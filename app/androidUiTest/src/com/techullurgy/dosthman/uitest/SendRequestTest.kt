package com.techullurgy.dosthman.uitest

import androidx.test.uiautomator.textAsString
import org.junit.Test

class SendRequestTest {
    /**
     * Sends to a closed local port: no real network is needed and the outcome is deterministic,
     * a failed request that the response panel reports as an error.
     */
    @Test
    fun unreachableHostShowsTheFailureState() = uiTest {
        openNewRequest()

        urlField().setText("http://127.0.0.1:1/")
        click("Send")

        // The failure panel shows in both layouts (phones switch to the Response page after Send).
        onElement(15_000) { textAsString() == "Request failed" }
    }
}
