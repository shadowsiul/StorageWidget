package com.example.storagewidget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.storagewidget.databinding.ActivityWidgetConfigBinding

class WidgetConfigActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWidgetConfigBinding
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)

        appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID

        val ownIds = AppWidgetManager.getInstance(this)
            .getAppWidgetIds(ComponentName(this, StorageWidgetProvider::class.java))
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || appWidgetId !in ownIds) {
            finish()
            return
        }

        enableEdgeToEdge()
        binding = ActivityWidgetConfigBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val basePadding = binding.root.paddingLeft
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = basePadding + bars.left,
                top = basePadding + bars.top,
                right = basePadding + bars.right,
                bottom = basePadding + bars.bottom
            )
            insets
        }

        when (WidgetPrefs.getTheme(this, appWidgetId)) {
            WidgetTheme.LIGHT -> binding.themeGroup.check(R.id.themeLight)
            WidgetTheme.DARK -> binding.themeGroup.check(R.id.themeDark)
        }

        val fromLauncher = intent?.action == AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
        binding.saveButton.text = getString(
            if (fromLauncher) R.string.widget_config_add else R.string.widget_config_save
        )
        binding.saveButton.setOnClickListener { saveAndFinish() }
    }

    private fun saveAndFinish() {
        val theme = if (binding.themeGroup.checkedRadioButtonId == R.id.themeDark) {
            WidgetTheme.DARK
        } else {
            WidgetTheme.LIGHT
        }
        WidgetPrefs.setTheme(this, appWidgetId, theme)

        val manager = AppWidgetManager.getInstance(this)
        StorageWidgetProvider.updateWidget(this, manager, appWidgetId)

        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(RESULT_OK, result)
        finish()
    }
}
