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
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private val bg = Color.rgb(12, 12, 18)
    private val panel = Color.rgb(25, 25, 36)
    private val accent = Color.rgb(150, 95, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(bg)
        }

        val brand = TextView(this).apply {
            text = "DIAMANDS CLIENT"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            letterSpacing = 0.12f
        }
        root.addView(brand, matchWrap())

        val subtitle = TextView(this).apply {
            text = "BEDROCK MOBILE • CLIENT HUB"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 30)
            letterSpacing = 0.1f
        }
        root.addView(subtitle, matchWrap())

        val play = Button(this).apply {
            text = "PLAY MINECRAFT"
            textSize = 16f
            setTextColor(Color.WHITE)
            setBackgroundColor(accent)
            setOnClickListener { launchMinecraft() }
        }
        root.addView(play, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 58).apply {
            bottomMargin = 18
        })

        addTile(root, "PVP HUB", "Quick access to your Bedrock PvP setup")
        addTile(root, "RESOURCE PACKS", "Open and import compatible .mcpack files") {
            openPackPicker()
        }
        addTile(root, "CLIENT SETTINGS", "App preferences and client information")
        addTile(root, "STATUS", "Minecraft integration: launcher mode")

        val note = TextView(this).apply {
            text = "This app launches Minecraft and helps organize compatible packs. It does not inject into or modify the live game."
            textSize = 12f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun addTile(root: LinearLayout, title: String, detail: String, action: (() -> Unit)? = null) {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 15, 18, 15)
            setBackgroundColor(panel)
            isClickable = action != null
            isFocusable = action != null
            if (action != null) setOnClickListener { action() }
        }
        val heading = TextView(this).apply {
            text = title
            textSize = 15f
            setTextColor(Color.WHITE)
        }
        val caption = TextView(this).apply {
            text = detail
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, 5, 0, 0)
        }
        tile.addView(heading, matchWrap())
        tile.addView(caption, matchWrap())
        root.addView(tile, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply { bottomMargin = 12 })
    }

    private fun launchMinecraft() {
        val intent = packageManager.getLaunchIntentForPackage("com.mojang.minecraftpe")
        if (intent != null) startActivity(intent)
        else Toast.makeText(this, "Minecraft Bedrock was not found on this device.", Toast.LENGTH_LONG).show()
    }

    private fun openPackPicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/zip",
                "application/octet-stream",
                "application/x-minecraft-pack"
            ))
        }
        try {
            startActivityForResult(intent, 42)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open file picker.", Toast.LENGTH_SHORT).show()
        }
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 42 && resultCode == RESULT_OK) {
            val uri: Uri? = data?.data
            if (uri != null) {
                val share = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, contentResolver.getType(uri) ?: "application/octet-stream")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    startActivity(share)
                } catch (_: Exception) {
                    Toast.makeText(this, "Select the file and open it with Minecraft.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
