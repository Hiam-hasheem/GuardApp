package com.example.motionsensor

import android.content.Context
import android.media.RingtoneManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var etCurrentPin: EditText
    private lateinit var etNewPin: EditText
    private lateinit var seekSensitivity: SeekBar
    private lateinit var tvSensitivityValue: TextView
    private lateinit var tvCurrentSound: TextView
    private lateinit var switchVibrate: Switch

    // Launches Android's built-in ringtone picker
    private val ringtonePicker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val uri = result.data
            ?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
        if (uri != null) {
            val name = RingtoneManager.getRingtone(requireContext(), uri).getTitle(requireContext())
            tvCurrentSound.text = "Sound: $name"
            prefs().edit().putString("alarm_uri", uri.toString()).apply()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_settings, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etCurrentPin      = view.findViewById(R.id.etCurrentPin)
        etNewPin          = view.findViewById(R.id.etNewPin)
        seekSensitivity   = view.findViewById(R.id.seekSensitivity)
        tvSensitivityValue = view.findViewById(R.id.tvSensitivityValue)
        tvCurrentSound    = view.findViewById(R.id.tvCurrentSound)
        switchVibrate     = view.findViewById(R.id.switchVibrate)

        loadSavedValues()

        // PIN change
        view.findViewById<android.widget.Button>(R.id.btnChangePin).setOnClickListener {
            val current = etCurrentPin.text.toString()
            val newPin  = etNewPin.text.toString()
            val savedPin = prefs().getString("pin", "1105") ?: "1105"

            when {
                current != savedPin  -> toast("Current PIN is incorrect")
                newPin.length < 4    -> toast("PIN must be at least 4 digits")
                newPin == current    -> toast("New PIN must be different")
                else -> {
                    prefs().edit().putString("pin", newPin).apply()
                    etCurrentPin.text.clear()
                    etNewPin.text.clear()
                    toast("PIN updated successfully!")
                }
            }
        }

        // Sensitivity slider  (maps 0-19 → 0.1 to 2.0)
        seekSensitivity.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar, progress: Int, fromUser: Boolean) {
                val value = 0.1f + progress * 0.1f
                tvSensitivityValue.text = "%.1f".format(value)
                if (fromUser) prefs().edit().putFloat("sensitivity", value).apply()
            }
            override fun onStartTrackingTouch(sb: SeekBar) {}
            override fun onStopTrackingTouch(sb: SeekBar) {}
        })

        // Ringtone picker
        view.findViewById<android.widget.Button>(R.id.btnPickSound).setOnClickListener {
            val intent = android.content.Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select alarm sound")
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            }
            ringtonePicker.launch(intent)
        }

        // Vibrate toggle
        switchVibrate.setOnCheckedChangeListener { _, checked ->
            prefs().edit().putBoolean("vibrate", checked).apply()
        }
    }

    private fun loadSavedValues() {
        val p = prefs()

        // Sensitivity
        val savedSensitivity = p.getFloat("sensitivity", 0.5f)
        val progress = ((savedSensitivity - 0.1f) / 0.1f).toInt().coerceIn(0, 19)
        seekSensitivity.progress = progress
        tvSensitivityValue.text = "%.1f".format(savedSensitivity)

        // Sound label
        val uriString = p.getString("alarm_uri", null)
        if (uriString != null) {
            val uri = android.net.Uri.parse(uriString)
            val name = RingtoneManager.getRingtone(requireContext(), uri)
                .getTitle(requireContext())
            tvCurrentSound.text = "Sound: $name"
        }

        // Vibrate
        switchVibrate.isChecked = p.getBoolean("vibrate", true)
    }

    private fun prefs() =
        requireContext().getSharedPreferences("motion_guard", Context.MODE_PRIVATE)

    private fun toast(msg: String) =
        Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}