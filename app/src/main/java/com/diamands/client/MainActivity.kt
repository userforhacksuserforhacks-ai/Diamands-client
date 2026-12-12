package com.diamands.client

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(9, 10, 18)
    private val panel = Color.rgb(22, 25, 39)
    private val panel2 = Color.rgb(30, 34, 52)
    private val accent = Color.rgb(145, 86, 255)
    private val aqua = Color.rgb(34, 218, 204)
    private val muted = Color.rgb(160, 166, 188)
    private val prefs by lazy { getSharedPreferences("diamands_modules", MODE_PRIVATE) }
    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showHome()
    }

    private fun rounded(color: Int, radius: Float = 22f): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius * resources.displayMetrics.density
        }

    private fun base(title: String, subtitle: String) {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 20, 22, 14)
        }
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        brandRow.addView(label("◆", 24f, aqua, true))
        brandRow.addView(label("  DIAMANDS CLIENT", 14f, Color.WHITE, true))
        val status = label("  ● READY", 10f, aqua, true).apply { gravity = Gravity.RIGHT }
        brandRow.addView(status, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        header.addView(brandRow)
        header.addView(label(title, 28f, Color.WHITE, true).apply { setPadding(0, 12, 0, 0) })
        header.addView(label(subtitle, 11f, muted, false))
        outer.addView(header)

        val scroll = ScrollView(this).apply { isFillViewport = true }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 6, 18, 18)
        }
        scroll.addView(content)
        outer.addView(scroll, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        // Fixed launch dock: remains visible even when the page content scrolls.
        val launchDock = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 10, 18, 10)
            setBackgroundColor(bg)
        }
        val launch = Button(this).apply {
            text = "▶   LAUNCH MINECRAFT"
            textSize = 17f
            isAllCaps = false
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            background = rounded(accent, 18f)
            minHeight = 62
            setPadding(18, 10, 18, 10)
            setOnClickListener { launchMinecraft() }
        }
        launchDock.addView(launch, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        outer.addView(launchDock)

        val nav = LinearLayout(this).apply {
            setPadding(10, 6, 10, 8)
            setBackgroundColor(panel)
            gravity = Gravity.CENTER
        }
        nav.addView(navButton("⌂  HOME") { showHome() }, weightParams())
        nav.addView(navButton("✦  MODS") { showMods() }, weightParams())
        nav.addView(navButton("▣  PACKS") { showPacks() }, weightParams())
        outer.addView(nav)
        setContentView(outer)
    }

    private fun weightParams() = LinearLayout.LayoutParams(0, 48, 1f)

    private fun label(text: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            setPadding(0, 3, 0, 3)
        }

    private fun navButton(text: String, action: () -> Unit) = Button(this).apply {
        this.text = text
        textSize = 10f
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = rounded(panel, 12f)
        setOnClickListener { action() }
    }

    private fun addHero() {
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 20)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(46, 37, 83), Color.rgb(16, 82, 91))
            ).apply { cornerRadius = 26f * resources.displayMetrics.density }
        }
        hero.addView(label("YOUR BEDROCK HUB", 10f, aqua, true))
        hero.addView(label("Ready to play?", 25f, Color.WHITE, true).apply {
            setPadding(0, 7, 0, 3)
        })
        hero.addView(label("Launch Minecraft from one place.", 13f, Color.WHITE, false))
        content.addView(hero, cardParams(14))
    }

    private fun cardParams(bottom: Int = 10) = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = (bottom * resources.displayMetrics.density).toInt() }

    private fun addCard(title: String, description: String, action: (() -> Unit)? = null) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(17, 15, 17, 15)
            background = rounded(panel, 18f)
            if (action != null) {
                isClickable = true
                isFocusable = true
                setOnClickListener { action() }
            }
        }
        card.addView(label(title, 15f, Color.WHITE, true))
        card.addView(label(description, 12f, muted, false).apply { setPadding(0, 4, 0, 0) })
        content.addView(card, cardParams())
    }

    private fun addModule(name: String, description: String, key: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(15, 11, 12, 11)
            background = rounded(panel, 16f)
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
        content.addView(row, cardParams(7))
    }

    private fun section(title: String) {
        content.addView(label(title, 12f, aqua, true).apply {
            setPadding(3, 14, 0, 9)
        })
    }

    private fun showHome() {
        base("DASHBOARD", "BEDROCK MOBILE  •  AD-FREE CLIENT HUB")
        addHero()
        addCard("✦  CLIENT MODULES", "Manage your saved PvP and HUD preferences.") { showMods() }
        addCard("▣  RESOURCE PACKS", "Import compatible .mcpack and .mcaddon files.") { showPacks() }
        addCard("●  CLEAN EXPERIENCE", "No advertisements. Simple controls and a dark interface.")
        addCard("ABOUT THIS CLIENT", "This app launches Minecraft and helps open resource packs. Module toggles are UI preferences, not live game modifications.")
    }

    private fun showMods() {
        base("MODULES", "YOUR PVP AND HUD PREFERENCES")
        addCard("MODULE SETTINGS", "Your switches are saved on this device. They do not currently change live gameplay.")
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
        addCard("INTEGRATION", "Real in-game effects require compatible Bedrock resource packs or supported game integration. This app does not inject code into Minecraft.")
    }

    private fun showPacks() {
        base("RESOURCE PACKS", "IMPORT AND OPEN BEDROCK PACKS")
        addCard("＋  IMPORT A PACK", "Choose a .mcpack or .mcaddon file to open it with Minecraft.") {
            openPackPicker()
        }
        addCard("SUPPORTED FILES", ".mcpack and .mcaddon files.")
        addCard("TIP", "Use packs compatible with your installed Minecraft Bedrock version.")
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
