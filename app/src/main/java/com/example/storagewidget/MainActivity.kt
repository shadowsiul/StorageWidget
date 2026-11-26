package com.example.storagewidget

import android.os.Bundle
import android.view.View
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
        val device = StorageInfo.loadAll(this)
        val internal = device.internal

        binding.usedValue.text = StorageInfo.formatBytes(internal.usedBytes)
        binding.totalValue.text = StorageInfo.formatBytes(internal.totalBytes)
        binding.freeValue.text = StorageInfo.formatBytes(internal.freeBytes)
        binding.usagePercent.text = getString(R.string.percent_used, internal.usedPercent)
        binding.usageBar.progress = internal.usedPercent

        val sd = device.sdCard
        if (sd != null) {
            binding.sdSection.visibility = View.VISIBLE
            binding.sdTitle.text = getString(R.string.sd_storage_title_named, sd.label)
            binding.sdUsedValue.text = StorageInfo.formatBytes(sd.usedBytes)
            binding.sdTotalValue.text = StorageInfo.formatBytes(sd.totalBytes)
            binding.sdFreeValue.text = StorageInfo.formatBytes(sd.freeBytes)
            binding.sdUsagePercent.text = getString(R.string.percent_used, sd.usedPercent)
            binding.sdUsageBar.progress = sd.usedPercent
        } else {
            binding.sdSection.visibility = View.GONE
        }
    }
}
