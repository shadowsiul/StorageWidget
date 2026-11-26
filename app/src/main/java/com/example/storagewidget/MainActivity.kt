package com.example.storagewidget

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.storagewidget.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        binding = ActivityMainBinding.inflate(layoutInflater)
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

        binding.refreshButton.setOnClickListener { refreshStorage() }
        refreshStorage()
    }

    override fun onResume() {
        super.onResume()
        refreshStorage()
        StorageWidgetProvider.refreshAll(this)
    }

    private fun refreshStorage() {
        val info = StorageInfo.load()
        binding.usedValue.text = StorageInfo.formatBytes(info.usedBytes)
        binding.totalValue.text = StorageInfo.formatBytes(info.totalBytes)
        binding.freeValue.text = StorageInfo.formatBytes(info.freeBytes)
        binding.usagePercent.text = getString(R.string.percent_used, info.usedPercent)
        binding.usageBar.progress = info.usedPercent
    }
}
