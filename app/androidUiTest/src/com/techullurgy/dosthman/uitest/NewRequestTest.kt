package com.techullurgy.dosthman.uitest

import org.junit.Test
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull

class NewRequestTest {
    @Test
    fun newRequestShowsTheUrlBarWithGetSelected() = uiTest {
        openNewRequest()
        element("GET")
        element("Save")
        element("Send")
    }

    @Test
    fun requestEditorTabsSwitchContent() = uiTest {
        openNewRequest()

        // Params is selected first and offers "Add Param".
        element("Add Param")

        click("Headers")
        element("Add Header")
        assertNull(elementOrNull("Add Param"))

        click("Body")
        assertNull(elementOrNull("Add Header"))
    }

    @Test
    fun paramsCanBeAddedAndRemoved() = uiTest {
        openNewRequest()

        click("Add Param")
        // The tab label gains a count once a row exists.
        element("Params (1)")
        assertNotNull(elementOrNull("Remove"))

        click("Remove")
        element("Params")
    }

    @Test
    fun methodCanBeChanged() = uiTest {
        openNewRequest()

        click("GET")
        click("POST")
        element("POST")
        assertNull(elementOrNull("GET"))
    }
}
