package com.example.servicefirsthometask

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import com.example.servicefirsthometask.ui.theme.ServicefirsthometaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ServicefirsthometaskTheme {
                val intent = Intent(this, CounterService::class.java)
                intent.putExtra("start_value", 5)

                ContextCompat.startForegroundService(this, intent)
            }
        }
    }
}