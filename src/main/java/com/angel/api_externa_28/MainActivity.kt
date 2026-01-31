package com.angel.api_externa_28

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.angel.api_externa_28.view.navigation.AppNavigation
import com.angel.api_externa_28.ui.theme.Apiexterna28Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Apiexterna28Theme {
                AppNavigation()
            }
        }
    }
}