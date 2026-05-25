package com.example.motionsensor

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.abs

class HomeFragment : Fragment(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var mediaPlayer: MediaPlayer? = null
    private lateinit var sensorAdapter: SensorAdapter

    private val sensorData = arrayListOf<String>()
    private var lastX = 0f
    private var lastY = 0f
    private var lastZ = 0f
    private var peakMotion = 0f
    private var guardMode = false
    private var alarmPlaying = false

    private val motionThreshold: Float
        get() {
            val prefs = requireContext().getSharedPreferences("motion_guard", Context.MODE_PRIVATE)
            return prefs.getFloat("sensitivity", 0.5f)
        }

    private val correctPin: String
        get() {
            val prefs = requireContext().getSharedPreferences("motion_guard", Context.MODE_PRIVATE)
            return prefs.getString("pin", "1105") ?: "1105"
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sensorManager = requireContext().getSystemService(Context.SENSOR_SERVICE) as SensorManager

        sensorAdapter = SensorAdapter(sensorData)
        view.findViewById<RecyclerView>(R.id.recyclerSensor).apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = sensorAdapter
        }

        view.findViewById<Button>(R.id.btnActivate).setOnClickListener {
            if (!guardMode) activateGuard()
        }

        view.findViewById<Button>(R.id.btnClear).setOnClickListener {
            sensorData.clear()
            sensorAdapter.notifyDataSetChanged()
        }

        view.findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(requireContext(), HistoryActivity::class.java))
        }
    }

    private fun activateGuard() {
        guardMode = true
        alarmPlaying = false
        peakMotion = 0f
        lastX = 0f; lastY = 0f; lastZ = 0f
        sensorManager.unregisterListener(this)
        sensorManager.registerListener(
            this,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_NORMAL
        )
        toast("Guard Mode Activated!")
    }

    private fun deactivateGuard(pinCorrect: Boolean) {
        val event = AlarmEvent(
            id = System.currentTimeMillis(),
            timestamp = System.currentTimeMillis(),
            peakMotion = peakMotion,
            pinCorrect = pinCorrect
        )
        AlarmStorage.save(requireContext(), event)

        guardMode = false
        alarmPlaying = false
        peakMotion = 0f
        lastX = 0f; lastY = 0f; lastZ = 0f
        sensorManager.unregisterListener(this)
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (!guardMode || event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        sensorData.add(0, "X: %.2f  Y: %.2f  Z: %.2f".format(x, y, z))
        if (sensorData.size > 5) sensorData.removeAt(sensorData.size - 1)
        sensorAdapter.notifyDataSetChanged()

        val dx = abs(x - lastX)
        val dy = abs(y - lastY)
        val dz = abs(z - lastZ)
        val maxDelta = maxOf(dx, dy, dz)
        if (maxDelta > peakMotion) peakMotion = maxDelta

        val initialized = lastX != 0f || lastY != 0f || lastZ != 0f
        if (initialized && !alarmPlaying &&
            (dx > motionThreshold || dy > motionThreshold || dz > motionThreshold)
        ) {
            alarmPlaying = true
            startAlarm()
            toast("ALARM! Phone moved!")
            promptPin()
        }
        lastX = x; lastY = y; lastZ = z
    }

    private fun startAlarm() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        val prefs = requireContext().getSharedPreferences("motion_guard", Context.MODE_PRIVATE)
        val uriString = prefs.getString("alarm_uri", null)
        val uri: Uri = if (uriString != null) Uri.parse(uriString)
        else android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI
        mediaPlayer = MediaPlayer.create(requireContext(), uri)
        mediaPlayer?.start()
    }

    private fun promptPin() {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = "Enter PIN"
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Enter PIN to stop alarm")
            .setView(input)
            .setCancelable(false)
            .setPositiveButton("OK") { _, _ ->
                if (input.text.toString() == correctPin) {
                    deactivateGuard(pinCorrect = true)
                    toast("Alarm stopped. Tap Activate to re-arm.")
                } else {
                    toast("Wrong PIN!")
                    promptPin()
                }
            }.show()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onDestroyView() {
        super.onDestroyView()
        sensorManager.unregisterListener(this)
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}