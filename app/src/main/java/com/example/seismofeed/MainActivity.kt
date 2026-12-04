package com.example.seismofeed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.seismofeed.ui.SeismoNavigation
import com.example.seismofeed.ui.theme.SeismoFeedTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as SeismoApplication).repository
        setContent {
            SeismoFeedTheme {
                SeismoNavigation(repository)
            }
        }
    }
}
