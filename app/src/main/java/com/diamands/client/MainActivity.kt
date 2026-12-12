package com.diamands.client

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(10, 10, 16)
    private val panel = Color.rgb(25, 25, 36)
    private val accent = Color.rgb(145, 86, 255)
    private val muted = Color.rgb(164, 164, 180)
    private val prefs by lazy { getSharedPreferences("diamands_modules", MODE_PRIVATE) }
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun base(title: String, subtitle: String) {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 26, 22, 18)
        }
        header.addView(label("DIAMANDS", 12f, accent, true))
        header.addView(label(title, 25f, Color.WHITE, true))
        header.addView(label(subtitle, 12f, muted, false))
        outer.addView(header)

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 4, 18, 24)
        }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val nav = LinearLayout(this).apply {
            setPadding(10, 8, 10, 8)
            setBackgroundColor(panel)
            gravity = Gravity.CENTER
        }
        nav.addView(navButton("HOME") { showHome() }, weightParams())
        nav.addView(navButton("MODS") { showMods() }, weightParams())
        nav.addView(navButton("PACKS") { showPacks() }, weightParams())
        outer.addView(nav)
        setContentView(outer)
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, 48, 1f)

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 4, 0, 4)
        }

    private fun navButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        textSize = 11f
        setTextColor(Color.WHITE)
        setBackgroundColor(panel)
        setOnClickListener { action() }
    }

    private fun addLaunchButton() {
        val launch = Button(this).apply {
            text = "LAUNCH MINECRAFT"
            textSize = 18f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            minHeight = 64
            setPadding(20, 14, 20, 14)
            setOnClickListener { launchMinecraft() }
        }
        content.addView(launch, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 14 })
    }

    private fun addCard(title: String, description: String, action: (() -> Unit)? = null) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 14, 16, 14)
            setBackgroundColor(panel)
            if (action != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
            }
        }
        card.addView(label(title, 15f, Color.WHITE, true))
        card.addView(label(description, 12f, muted, false))
        content.addView(card, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 10 })
    }

    private fun addModule(name: String, description: String, key: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(14, 10, 12, 10)
            setBackgroundColor(panel)
        }
        val textCol = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        textCol.addView(label(name, 14f, Color.WHITE, true))
        textCol.addView(label(description, 11f, muted, false))
        row.addView(textCol, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val toggle = Switch(this).apply {
            isChecked = prefs.getBoolean(key, false)
            setOnCheckedChangeListener { _, checked ->
                prefs.edit().putBoolean(key, checked).apply()
            }
        }
        row.addView(toggle)
        content.addView(row, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 8 })
    }

    private fun section(title: String) {
        content.addView(label(title, 13f, accent, true).apply {
            setPadding(2, 14, 0, 8)
        })
    }

    private fun showHome() {
        base("CLIENT", "BEDROCK MOBILE • CLEAN • AD-FREE")
        addLaunchButton()
        addCard("CLIENT MODULES", "Open your Lunar-style module list with saved toggles") { showMods() }
        addCard("RESOURCE PACKS", "Import compatible .mcpack or .mcaddon files") { showPacks() }
        addCard("NO ADS", "No advertising SDK or ad placements are included.")
        addCard("INTEGRATION STATUS", "Launcher mode. This app does not inject code into Minecraft.")
    }

    private fun showMods() {
        base("MODULES", "LUNAR-STYLE MODULE MENU")
        addCard("MODULE PRESETS", "Switches are saved on this device. A switch alone does not change Minecraft gameplay.")
        section("HUD")
        addModule("FPS Counter", "FPS overlay concept", "fps")
        addModule("CPS Counter", "Tap counter concept", "cps")
        addModule("Coordinates", "Position HUD concept", "coords")
        addModule("Keystrokes", "Input display concept", "keys")
        section("VISUAL")
        addModule("Low Fire", "Low-fire pack preference", "low_fire")
        addModule("Clear Water", "Clear-water pack preference", "clear_water")
        addModule("Custom Crosshair", "Crosshair pack preference", "crosshair")
        addModule("Damage Particles", "Particle style preference", "particles")
        section("PVP")
        addModule("Combo Counter", "Combo HUD concept", "combo")
        addModule("Hit Color", "Hit feedback preference", "hit_color")
        addCard("IMPORTANT", "These are saved client settings/UI prototypes. Real in-game HUDs and visual changes need compatible Bedrock packs or supported game integration. This app cannot inject into the live game.")
    }

    private fun showPacks() {
        base("PACKS", "RESOURCE PACK MANAGER")
        addCard("IMPORT RESOURCE PACK", "Choose a .mcpack or .mcaddon file and open it with Minecraft") {
            openPackPicker()
        }
        addCard("SUPPORTED FILES", ".mcpack and .mcaddon files are handled by Minecraft when installed.")
        addCard("TIP", "Only use packs compatible with your installed Bedrock version.")
    }

    private fun launchMinecraft() {
        val intent = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (intent != null) {
            try {
                startActivity(intent)
            } catch (_: Exception) {
                Toast.makeText(this, "Could not open Minecraft.", Toast.LENGTH_LONG).show()
            }
        } else {
            Toast.makeText(this, "Minecraft Bedrock was not found. Install Minecraft first.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openPackPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/zip", "application/octet-stream", "application/x-minecraft-pack"
            ))
        }
        try { startActivityForResult(intent, 42) }
        catch (_: Exception) { Toast.makeText(this, "Could not open file picker.", Toast.LENGTH_SHORT).show() }
    }

    @Deprecated("Deprecated by Android, retained for compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 42 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, contentResolver.getType(uri) ?: "application/octet-stream")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try { startActivity(viewIntent) }
                catch (_: Exception) {
                    Toast.makeText(this, "Open the selected pack with Minecraft.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
