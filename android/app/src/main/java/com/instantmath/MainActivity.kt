package com.instantmath

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.instantmath.ai.AiPrefs
import com.instantmath.overlay.OverlayService

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val deepSeekApiKey = findViewById<EditText>(R.id.deepseek_api_key)
        val deepSeekModel = findViewById<EditText>(R.id.deepseek_model)
        val aiEndpoint = findViewById<EditText>(R.id.ai_endpoint)

        deepSeekApiKey.setText(AiPrefs.getDeepSeekApiKey(this))
        deepSeekModel.setText(AiPrefs.getDeepSeekModel(this))
        aiEndpoint.setText(AiPrefs.getEndpoint(this))

        findViewById<Button>(R.id.btn_grant_overlay).setOnClickListener {
            requestOverlayPermission()
        }

        findViewById<Button>(R.id.btn_start).setOnClickListener {
            if (!canDrawOverlays()) {
                Toast.makeText(this, "请先授权显示悬浮窗", Toast.LENGTH_SHORT).show()
                requestOverlayPermission()
                return@setOnClickListener
            }
            OverlayService.start(this)
        }

        findViewById<Button>(R.id.btn_stop).setOnClickListener {
            OverlayService.stop(this)
        }

        findViewById<Button>(R.id.btn_save_ai).setOnClickListener {
            AiPrefs.setEndpoint(this, aiEndpoint.text.toString().trim())
            AiPrefs.setDeepSeekApiKey(this, deepSeekApiKey.text.toString().trim())
            AiPrefs.setDeepSeekModel(this, deepSeekModel.text.toString().trim())
            Toast.makeText(this, "已保存", Toast.LENGTH_SHORT).show()
        }
    }

    private fun canDrawOverlays(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this)
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        startActivity(intent)
    }
}
