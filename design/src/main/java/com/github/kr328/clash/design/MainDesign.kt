package com.github.kr328.clash.design

import android.content.Context
import android.view.View
import androidx.appcompat.app.AlertDialog
import com.github.kr328.clash.core.model.TunnelState
import com.github.kr328.clash.core.model.Proxy
import com.github.kr328.clash.core.util.trafficDownload
import com.github.kr328.clash.core.util.trafficTotal
import com.github.kr328.clash.core.util.trafficUpload
import com.github.kr328.clash.design.databinding.DesignAboutBinding
import com.github.kr328.clash.design.databinding.DesignMainBinding
import com.github.kr328.clash.design.util.layoutInflater
import com.github.kr328.clash.design.util.resolveThemedColor
import com.github.kr328.clash.design.util.root
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainDesign(context: Context) : Design<MainDesign.Request>(context) {
    enum class Request {
        ToggleStatus,
        SetModeDirect,
        SetModeRule,
        SetModeGlobal,
        RefreshLatency,
        OpenProxy,
        OpenProfiles,
        OpenProviders,
        OpenLogs,
        OpenSettings,
        OpenHelp,
        OpenAbout,
    }

    private val binding = DesignMainBinding
        .inflate(context.layoutInflater, context.root, false)

    override val root: View
        get() = binding.root

    suspend fun setProfileName(name: String?) {
        withContext(Dispatchers.Main) {
            binding.profileName = name
        }
    }

    suspend fun setClashRunning(running: Boolean) {
        withContext(Dispatchers.Main) {
            binding.clashRunning = running
            if (!running) {
                binding.uploadSpeed = context.getString(R.string.format_rate, "0 Bytes")
                binding.downloadSpeed = context.getString(R.string.format_rate, "0 Bytes")
                binding.trafficChart.clearSamples()
            }
        }
    }

    suspend fun setForwarded(value: Long) {
        withContext(Dispatchers.Main) {
            binding.forwarded = value.trafficTotal()
        }
    }

    suspend fun setTrafficNow(value: Long) {
        withContext(Dispatchers.Main) {
            binding.uploadSpeed = context.getString(R.string.format_rate, value.trafficUpload())
            binding.downloadSpeed = context.getString(R.string.format_rate, value.trafficDownload())
            binding.trafficChart.addSample(value)
        }
    }

    suspend fun setMode(mode: TunnelState.Mode) {
        withContext(Dispatchers.Main) {
            binding.mode = when (mode) {
                TunnelState.Mode.Direct -> context.getString(R.string.direct_mode)
                TunnelState.Mode.Global -> context.getString(R.string.global_mode)
                TunnelState.Mode.Rule -> context.getString(R.string.rule_mode)
                else -> context.getString(R.string.rule_mode)
            }
            binding.modeDirectSelected = mode == TunnelState.Mode.Direct
            binding.modeGlobalSelected = mode == TunnelState.Mode.Global
            binding.modeRuleSelected = mode == TunnelState.Mode.Rule
        }
    }

    suspend fun setLatencyNodes(nodes: List<Proxy>) {
        withContext(Dispatchers.Main) {
            binding.latencyNodes.setNodes(nodes)
        }
    }

    suspend fun setLatencyLoading(loading: Boolean) {
        withContext(Dispatchers.Main) {
            binding.latencyLoading = loading
        }
    }

    suspend fun setHasProviders(has: Boolean) {
        withContext(Dispatchers.Main) {
            binding.hasProviders = has
        }
    }

    suspend fun showAbout(versionName: String) {
        withContext(Dispatchers.Main) {
            val binding = DesignAboutBinding.inflate(context.layoutInflater).apply {
                this.versionName = versionName
            }

            AlertDialog.Builder(context)
                .setView(binding.root)
                .show()
        }
    }

    init {
        binding.self = this
        binding.forwarded = context.getString(R.string.traffic_zero)
        binding.uploadSpeed = context.getString(R.string.format_rate, "0 Bytes")
        binding.downloadSpeed = context.getString(R.string.format_rate, "0 Bytes")
        binding.latencyLoading = false
        binding.modeDirectSelected = false
        binding.modeRuleSelected = true
        binding.modeGlobalSelected = false

        binding.colorClashStarted = context.resolveThemedColor(com.google.android.material.R.attr.colorPrimary)
        binding.colorClashStopped = context.resolveThemedColor(R.attr.colorClashStopped)
        binding.colorModeText = context.resolveThemedColor(com.google.android.material.R.attr.colorControlNormal)
        binding.colorModeSelectedText = 0xFFFFFFFF.toInt()
    }

    fun request(request: Request) {
        requests.trySend(request)
    }
}
