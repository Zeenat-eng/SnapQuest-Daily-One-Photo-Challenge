package com.example.snapquest

import android.app.*
import android.content.*
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val channelId = "daily_reminder_channel"

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create Notification Channel
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Daily Reminder",
                NotificationManager.IMPORTANCE_HIGH
            )

            notificationManager.createNotificationChannel(channel)
        }

        // Open app when clicked
        val intentOpen = Intent(context, MainActivity::class.java)

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intentOpen,
            PendingIntent.FLAG_IMMUTABLE
        )

        // Reminder Notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("Daily Photo Reminder 📸")
            .setContentText("Don't forget to upload your photo today!")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(1, notification)

        val user = FirebaseAuth.getInstance().currentUser

        if (user != null) {

            val notificationData = hashMapOf(
                "userId" to user.uid,
                "message" to "Daily Reminder: Upload your photo today!",
                "timestamp" to System.currentTimeMillis()
            )

            FirebaseFirestore.getInstance()
                .collection("notifications")
                .add(notificationData)
        }
    }
}