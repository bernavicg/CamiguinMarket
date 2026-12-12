package com.camiguinmarket.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.navigation.CamiguinNavHost
import com.camiguinmarket.app.ui.theme.CamiguinMarketTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CamiguinMarketTheme {
                val vm: MarketViewModel = viewModel()
                CamiguinNavHost(vm)
            }
        }
    }
}
