package com.example.emailpopup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.emailpopup.ui.EmailAutocompleteRoute
import com.example.emailpopup.ui.theme.EmailPopupTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmailPopupTheme {
                EmailAutocompleteRoute()
            }
        }
    }
}
