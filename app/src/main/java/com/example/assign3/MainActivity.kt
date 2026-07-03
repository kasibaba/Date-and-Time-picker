package com.example.assign3

import android.Manifest
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private val CHANNEL_ID = "schedule_channel"
    private val NOTIFICATION_ID = 1

    private var selectedYear = 0
    private var selectedMonth = 0
    private var selectedDay = 0
    private var selectedHour = 0
    private var selectedMinute = 0
    private var isDateSet = false
    private var isTimeSet = false

    private lateinit var tvSelectedDateTime: TextView

    // Permission launcher for Android 13+
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) sendNotification()
        else Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime)

        createNotificationChannel()

        findViewById<Button>(R.id.btnPickDate).setOnClickListener { showDatePicker() }
        findViewById<Button>(R.id.btnPickTime).setOnClickListener { showTimePicker() }
        findViewById<Button>(R.id.btnSchedule).setOnClickListener { onScheduleClicked() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, year, month, day ->
                selectedYear = year
                selectedMonth = month
                selectedDay = day
                isDateSet = true
                updateLabel()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val cal = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _, hour, minute ->
                selectedHour = hour
                selectedMinute = minute
                isTimeSet = true
                updateLabel()
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            true
        ).show()
    }

    private fun updateLabel() {
        val datePart = if (isDateSet) "%02d/%02d/%04d".format(selectedDay, selectedMonth + 1, selectedYear) else "—"
        val timePart = if (isTimeSet) "%02d:%02d".format(selectedHour, selectedMinute) else "—"
        tvSelectedDateTime.text = "Scheduled: $datePart at $timePart"
    }

    private fun onScheduleClicked() {
        if (!isDateSet || !isTimeSet) {
            Toast.makeText(this, "Please select both date and time", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        sendNotification()
    }

    private fun sendNotification() {
        val dateStr = "%02d/%02d/%04d".format(selectedDay, selectedMonth + 1, selectedYear)
        val timeStr = "%02d:%02d".format(selectedHour, selectedMinute)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Schedule Confirmed")
            .setContentText("Your event is set for $dateStr at $timeStr")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("Your event has been scheduled.\nDate: $dateStr\nTime: $timeStr"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, notification)

        Toast.makeText(this, "Notification sent!", Toast.LENGTH_SHORT).show()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Schedule Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Shows confirmed schedule notifications"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}