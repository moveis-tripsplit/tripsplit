
@file:Suppress("FunctionName")

package com.imd.tripsplit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.imd.tripsplit.di.initKoin
import com.imd.tripsplit.presentation.navigation.TripSplitNavHost
import com.imd.tripsplit.presentation.theme.TripSplitTheme

@Composable
@Preview
fun App() {
    initKoin()

    TripSplitTheme {
        TripSplitNavHost()
    }
}
