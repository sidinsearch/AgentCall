package com.callagent.gateway.dialer

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.callagent.gateway.network.NetworkGatewayActivity
import com.callagent.gateway.usb.UsbGatewayActivity

/** Branded gateway entry screen with the same card and colour language as the dialer. */
class GatewayActivity : Activity() {
    // Match Compose theme colors from Color.kt
    private val pageBackground = Color.rgb(17, 24, 39)      // Background #111827
    private val surfaceColor = Color.rgb(31, 41, 55)        // BackgroundElevated #1F2937
    private val primary = Color.rgb(15, 118, 110)          // Primary #0F766E
    private val primaryDark = Color.rgb(20, 184, 166)       // PrimaryLight #14B8A6
    private val primarySoft = Color.rgb(6, 95, 88)         // PrimaryDark-ish for backgrounds
    private val textPrimary = Color.rgb(249, 250, 251)     // TextPrimary #F9FAFB
    private val label = Color.rgb(156, 163, 175)           // TextSecondary #9CA3AF
    private val muted = Color.rgb(107, 114, 128)           // TextMuted #6B7280
    private val border = Color.rgb(55, 65, 81)             // Border #374151

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        window.statusBarColor = pageBackground
        window.navigationBarColor = pageBackground
        setContentView(buildContent())
    }

    private fun buildContent(): View = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(pageBackground)
        setPadding(dp(16), dp(16), dp(16), dp(24))

        // Header row with back button, title, and badge
        addView(LinearLayout(this@GatewayActivity).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@GatewayActivity).apply {
                text = "←"
                textSize = 24f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(primaryDark)
                gravity = Gravity.CENTER
                includeFontPadding = false
                setOnClickListener { finish() }
                layoutParams = LinearLayout.LayoutParams(dp(42), dp(42))
            })
            addView(TextView(this@GatewayActivity).apply {
                text = "Gateway"
                textSize = 20f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(textPrimary)
                gravity = Gravity.CENTER_VERTICAL
                includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(0, dp(42), 1f)
            })
            addView(TextView(this@GatewayActivity).apply {
                text = "SELECT"
                textSize = 10f
                letterSpacing = 0.08f
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(primaryDark)
                gravity = Gravity.CENTER_VERTICAL
                includeFontPadding = false
                background = rounded(primarySoft, dp(12), Color.TRANSPARENT)
                setPadding(dp(12), dp(6), dp(12), dp(6))
            })
        })

        addView(TextView(this@GatewayActivity).apply {
            text = "Choose connection mode"
            textSize = 26f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primaryDark)
            setPadding(dp(0), dp(20), 0, dp(0))
        })
        addView(TextView(this@GatewayActivity).apply {
            text = "Connect AgentCall via cable or secure private network."
            textSize = 14f
            setTextColor(muted)
            setLineSpacing(2f, 1f)
            setPadding(dp(0), dp(8), 0, dp(20))
        })

        addModeCard(
            icon = "⌁",
            eyebrow = "FASTEST SETUP",
            title = "USB connection",
            detail = "Use a cable and Android debugging for a reliable local connection.",
            action = "Use USB",
            onClick = { startActivity(Intent(this@GatewayActivity, UsbGatewayActivity::class.java)) },
        )
        addModeCard(
            icon = "◉",
            eyebrow = "WIRELESS",
            title = "Network connection",
            detail = "Use Tailscale or a private LAN with authenticated pairing.",
            action = "Use network",
            onClick = { startActivity(Intent(this@GatewayActivity, NetworkGatewayActivity::class.java)) },
        )

        addView(TextView(this@GatewayActivity).apply {
            text = "SECURE BY DEFAULT\nNetwork mode keeps the phone endpoint private and requires pairing before any call action."
            textSize = 12f
            setLineSpacing(2f, 1f)
            setTextColor(muted)
            setPadding(dp(4), dp(20), dp(4), 0)
        })
    }

    private fun LinearLayout.addModeCard(
        icon: String,
        eyebrow: String,
        title: String,
        detail: String,
        action: String,
        onClick: () -> Unit,
    ) {
        val card = LinearLayout(this@GatewayActivity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = rounded(surfaceColor, dp(14), border)
            isClickable = true
            setOnClickListener { onClick() }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(12) }
        }
        // Header row: icon + text column
        card.addView(LinearLayout(this@GatewayActivity).apply {
            gravity = Gravity.CENTER_VERTICAL
            // Icon badge
            val badge = TextView(this@GatewayActivity).apply {
                text = icon
                textSize = 22f
                gravity = Gravity.CENTER
                setTextColor(primaryDark)
                background = rounded(0F065E58.toInt(), dp(12), Color.TRANSPARENT)
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            }
            addView(badge)
            // Icon + title column
            addView(LinearLayout(this@GatewayActivity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(14), 0, 0, 0)
                addView(TextView(this@GatewayActivity).apply {
                    text = eyebrow
                    textSize = 10f
                    letterSpacing = 0.08f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(primaryDark)
                })
                addView(TextView(this@GatewayActivity).apply {
                    text = title
                    textSize = 18f
                    setTypeface(typeface, Typeface.BOLD)
                    setTextColor(textPrimary)
                    setPadding(0, dp(4), 0, 0)
                })
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
        })
        // Detail text
        card.addView(TextView(this@GatewayActivity).apply {
            text = detail
            textSize = 14f
            setTextColor(label)
            setLineSpacing(2f, 1f)
            setPadding(dp(0), dp(14), dp(0), dp(14))
        })
        // Action button
        card.addView(TextView(this@GatewayActivity).apply {
            text = "$action   →"
            textSize = 14f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(primaryDark)
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(primarySoft, dp(10), Color.TRANSPARENT)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        })
        addView(card)
    }

    private fun rounded(fill: Int, radius: Int, stroke: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius.toFloat()
            if (stroke != Color.TRANSPARENT) setStroke(dp(1), stroke)
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
