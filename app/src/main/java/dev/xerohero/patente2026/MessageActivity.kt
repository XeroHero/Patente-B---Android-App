package dev.xerohero.patente2026

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

/** Full screen used for the quiz result and for confirming a progress reset. */
class MessageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_message)
        padForSystemBars()

        val reset = intent.getBooleanExtra(EXTRA_RESET, false)
        findViewById<TextView>(R.id.title).setText(if (reset) R.string.reset else R.string.result)
        findViewById<TextView>(R.id.message).text =
            if (reset) getString(R.string.reset_confirm) else intent.getStringExtra(EXTRA_MESSAGE)

        findViewById<Button>(R.id.btn_ok).setOnClickListener {
            if (reset) Progress(this).reset()
            finish()
        }
        findViewById<Button>(R.id.btn_cancel).apply {
            visibility = if (reset) View.VISIBLE else View.GONE
            setOnClickListener { finish() }
        }
    }

    companion object {
        private const val EXTRA_MESSAGE = "message"
        private const val EXTRA_RESET = "reset"

        fun result(context: Context, message: String): Intent =
            Intent(context, MessageActivity::class.java).putExtra(EXTRA_MESSAGE, message)

        fun confirmReset(context: Context): Intent =
            Intent(context, MessageActivity::class.java).putExtra(EXTRA_RESET, true)
    }
}