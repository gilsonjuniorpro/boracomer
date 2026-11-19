package com.boracomer.androidtest

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.rules.ActivityScenarioRule

/**
 * Shared Compose rule host for screen-level instrumented tests that set content
 * without launching the Hilt [com.boracomer.MainActivity].
 */
fun createBoraComerComposeRule():
    AndroidComposeTestRule<ActivityScenarioRule<ComponentActivity>, ComponentActivity> =
    createAndroidComposeRule()
