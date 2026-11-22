package com.example.safekid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.safekid.navigation.SafeKidNavGraph
import com.example.safekid.ui.theme.SafeKidTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SafeKidTheme {
                SafeKidNavGraph()
            }
        }
    }
}
