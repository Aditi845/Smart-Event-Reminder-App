//package com.android.eventeaseproject
//
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.android.eventeaseproject.navigation.NavGraph
//import com.android.eventeaseproject.ui.theme.EventEaseProjectTheme
//import com.android.eventeaseproject.utils.createNotificationChannels
//import com.android.eventeaseproject.viewmodel.EventViewModel
//
//class MainActivity : ComponentActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        // CO3: Create notification channels on app start
//        createNotificationChannels(this)
//        enableEdgeToEdge()
//        setContent {
//            val vm: EventViewModel = viewModel()
//            val darkMode by vm.darkMode.collectAsState()
//            // CO4: Material Theming applied based on DataStore preference
//            EventEaseProjectTheme(darkTheme = darkMode) {
//                NavGraph(vm = vm)
//            }
//        }
//    }
//}

//package com.android.eventeaseproject
//
//import android.Manifest
//import android.os.Build
//import android.os.Bundle
//import androidx.activity.ComponentActivity
//import androidx.activity.compose.setContent
//import androidx.activity.enableEdgeToEdge
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.lifecycle.viewmodel.compose.viewModel
//import com.android.eventeaseproject.navigation.NavGraph
//import com.android.eventeaseproject.ui.theme.EventEaseProjectTheme
//import com.android.eventeaseproject.utils.createNotificationChannels
//import com.android.eventeaseproject.viewmodel.EventViewModel
//
//class MainActivity : ComponentActivity() {
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        // Create notification channels
//        createNotificationChannels(this)
//
//        // Request notification permission for Android 13+
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            requestPermissions(
//                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
//                1
//            )
//        }
//
//        enableEdgeToEdge()
//
//        setContent {
//
//            val vm: EventViewModel = viewModel()
//            val darkMode by vm.darkMode.collectAsState()
//
//            EventEaseProjectTheme(darkTheme = darkMode) {
//                NavGraph(vm = vm)
//            }
//        }
//    }
//}



package com.android.eventeaseproject

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.android.eventeaseproject.navigation.NavGraph
import com.android.eventeaseproject.ui.theme.EventEaseProjectTheme
import com.android.eventeaseproject.utils.createNotificationChannels
import com.android.eventeaseproject.viewmodel.EventViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create notification channels
        createNotificationChannels(this)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    100
                )
            }
        }

        enableEdgeToEdge()

        setContent {
            val vm: EventViewModel = viewModel()
            val darkMode by vm.darkMode.collectAsState()

            EventEaseProjectTheme(darkTheme = darkMode) {
                NavGraph(vm = vm)
            }
        }
    }
}