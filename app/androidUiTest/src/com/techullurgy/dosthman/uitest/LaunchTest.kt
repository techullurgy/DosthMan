package com.techullurgy.dosthman.uitest

import org.junit.Test
import org.junit.Assert.assertNotNull

class LaunchTest {
    @Test
    fun appStartsOnTheEmptyWorkspace() = uiTest {
        element("No request selected")
        element("New Request")
    }

    @Test
    fun emptyWorkspaceOffersTheSidebarOnPhones() = uiTest {
        if (!isExpandedLayout()) {
            assertNotNull(elementOrNull("View Requests"))
        }
    }
}
