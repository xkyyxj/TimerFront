package org.serpent.timer_front

import android.Manifest
import org.serpent.timer_front.BuildConfig
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.ContextCompat
import org.serpent.timer_front.auth.OneClickLoginHelper
import org.serpent.timer_front.notification.FocusServiceManager
import org.serpent.timer_front.notification.NotificationManager

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Permission granted
        } else {
            // Permission denied
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Initialize Notification Manager
        NotificationManager.setContext(this)
        FocusServiceManager.setContext(this)

        // Initialize One-Click Login SDK
        OneClickLoginHelper.setContext(this)
        OneClickLoginHelper.setActivity(this)
        OneClickLoginHelper.init(BuildConfig.ALICLOUD_KEY_ID, BuildConfig.ALICLOUD_KEY_SECRET)

        // Request notification permission for Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        setContent {
            App()
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
