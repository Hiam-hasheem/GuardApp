package com.example.motionsensor

import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment

class FakeCallFragment : Fragment() {

    private var ringtone: MediaPlayer? = null
    private var countDownTimer: CountDownTimer? = null
    private var callTimer: CountDownTimer? = null
    private var secondsElapsed = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_fakecall, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val etCallerName    = view.findViewById<EditText>(R.id.etCallerName)
        val etCallerNumber  = view.findViewById<EditText>(R.id.etCallerNumber)
        val etDelay         = view.findViewById<EditText>(R.id.etDelay)
        val btnFakeCall     = view.findViewById<Button>(R.id.btnFakeCall)
        val tvCallStatus    = view.findViewById<TextView>(R.id.tvCallStatus)

        val layoutSetup     = view.findViewById<View>(R.id.layoutSetup)
        val layoutIncoming  = view.findViewById<View>(R.id.layoutIncoming)
        val layoutActiveCall= view.findViewById<View>(R.id.layoutActiveCall)

        val tvAvatar        = view.findViewById<TextView>(R.id.tvAvatar)
        val tvCallerName    = view.findViewById<TextView>(R.id.tvCallerName)
        val tvCallerNumber  = view.findViewById<TextView>(R.id.tvCallerNumber)
        val tvActiveCallerName = view.findViewById<TextView>(R.id.tvActiveCallerName)
        val tvCallDuration  = view.findViewById<TextView>(R.id.tvCallDuration)

        val btnDecline      = view.findViewById<Button>(R.id.btnDecline)
        val btnAnswer       = view.findViewById<Button>(R.id.btnAnswer)
        val btnEndCall      = view.findViewById<Button>(R.id.btnEndCall)

        btnFakeCall.setOnClickListener {
            val name   = etCallerName.text.toString().ifBlank { "Mom" }
            val number = etCallerNumber.text.toString().ifBlank { "+1 234 567 8900" }
            val delay  = etDelay.text.toString().toLongOrNull() ?: 5L

            // hide keyboard
            val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)

            btnFakeCall.isEnabled = false
            tvCallStatus.text = "Incoming call in ${delay}s..."

            countDownTimer = object : CountDownTimer(delay * 1000, 1000) {
                override fun onTick(ms: Long) {
                    tvCallStatus.text = "Incoming call in ${ms / 1000}s..."
                }
                override fun onFinish() {
                    // show incoming call fullscreen
                    tvAvatar.text = name.first().uppercaseChar().toString()
                    tvCallerName.text = name
                    tvCallerNumber.text = number
                    tvActiveCallerName.text = name

                    layoutSetup.visibility = View.GONE
                    layoutIncoming.visibility = View.VISIBLE

                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ringtone = MediaPlayer.create(requireContext(), uri)
                    ringtone?.isLooping = true
                    ringtone?.start()
                }
            }.start()
        }

        btnDecline.setOnClickListener {
            stopRingtone()
            layoutIncoming.visibility = View.GONE
            layoutSetup.visibility = View.VISIBLE
            btnFakeCall.isEnabled = true
            tvCallStatus.text = "Call declined"
        }

        btnAnswer.setOnClickListener {
            stopRingtone()
            layoutIncoming.visibility = View.GONE
            layoutActiveCall.visibility = View.VISIBLE

            secondsElapsed = 0
            tvCallDuration.text = "00:00"
            callTimer = object : CountDownTimer(Long.MAX_VALUE, 1000) {
                override fun onTick(ms: Long) {
                    secondsElapsed++
                    val min = secondsElapsed / 60
                    val sec = secondsElapsed % 60
                    tvCallDuration.text = "%02d:%02d".format(min, sec)
                }
                override fun onFinish() {}
            }.start()
        }

        btnEndCall.setOnClickListener {
            callTimer?.cancel()
            layoutActiveCall.visibility = View.GONE
            layoutSetup.visibility = View.VISIBLE
            btnFakeCall.isEnabled = true
            tvCallStatus.text = "Call ended"
        }
    }

    private fun stopRingtone() {
        ringtone?.stop()
        ringtone?.release()
        ringtone = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        countDownTimer?.cancel()
        callTimer?.cancel()
        stopRingtone()
    }
}