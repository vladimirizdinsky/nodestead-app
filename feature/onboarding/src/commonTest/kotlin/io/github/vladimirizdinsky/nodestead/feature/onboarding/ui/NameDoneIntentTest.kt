package io.github.vladimirizdinsky.nodestead.feature.onboarding.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NameDoneIntentTest {
    private val filledIn = OnboardingUiState(link = "https://home.example.org/invite/abc", name = "Alex")

    @Test
    fun doneJoinsAFilledInForm() {
        assertEquals(OnboardingIntent.Join, nameDoneIntent(filledIn))
    }

    @Test
    fun doneOnlyHidesTheKeyboardWhenTheFormCannotBeSent() {
        assertNull(nameDoneIntent(filledIn.copy(name = " ")))
        assertNull(nameDoneIntent(filledIn.copy(link = "")))
        assertNull(nameDoneIntent(filledIn.copy(isJoining = true)))
        assertNull(nameDoneIntent(filledIn.copy(localNetworkAccess = LocalNetworkAccessStatus.Requesting)))
    }
}
