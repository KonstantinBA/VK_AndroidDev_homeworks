package com.example.vk_hw1_empty_activity

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.vk_hw1_empty_activity.ui.theme.VK_HW1_Empty_activityTheme

/**
 * Фрагмент с Compose-экраном котиков и логикой уведомлений.
 */
class CatsFragment : Fragment(R.layout.fragment_cats) {

    companion object {
        private const val REQUEST_POST_NOTIFICATIONS = 100
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val composeView: ComposeView = view.findViewById(R.id.compose_view)
        composeView.setContent {
            VK_HW1_Empty_activityTheme {
                CatsScreen(
                    onCatClick = { index ->
                        showCatNotification(index)
                    }
                )
            }
        }
    }

    /**
     * Проверка, есть ли разрешение на показ уведомлений.
     */
    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Запрос разрешения на показ уведомлений (Android 13+).
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_POST_NOTIFICATIONS
            )
        }
    }

    /**
     * Создаёт и показывает уведомление с номером котика.
     */
    private fun showCatNotification(position: Int) {
        if (!hasNotificationPermission()) {
            requestNotificationPermission()
            return
        }

        val context = requireContext()
        val channelId = getString(R.string.cats_notification_channel_id)
        val channelName = getString(R.string.cats_notification_channel_name)

        val notificationManager =
            ContextCompat.getSystemService(context, NotificationManager::class.java)
                ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                channelName,
                NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(
                getString(R.string.notification_text, position + 1)
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        notificationManager.notify(position, notification)
    }
}
