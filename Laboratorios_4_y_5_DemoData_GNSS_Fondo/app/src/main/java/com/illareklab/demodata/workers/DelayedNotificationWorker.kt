package com.illareklab.demodata.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class DelayedNotificationWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    companion object {
        const val INPUT_MESSAGE = "input_message"
    }

    override fun doWork(): Result {
        val message = inputData.getString(INPUT_MESSAGE) ?: "Mensaje vacío"

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel("fleet_alerts", "Alertas DemoData", NotificationManager.IMPORTANCE_HIGH)
            )
        }

        manager.notify(
            System.currentTimeMillis().toInt(),
            NotificationCompat.Builder(applicationContext, "fleet_alerts")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Recordatorio DemoData")
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .build()
        )
        return Result.success()
    }
}
