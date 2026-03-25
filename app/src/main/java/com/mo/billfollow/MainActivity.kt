package com.mo.billfollow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.mo.billfollow.ui.theme.BillFollowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            BillFollowTheme {
                AppNavigation()
            }
        }
    }
}