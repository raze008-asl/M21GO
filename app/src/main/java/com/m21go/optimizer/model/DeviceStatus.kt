package com.m21go.optimizer.model

data class DeviceStatus(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val batteryPercent: Int?,
    val batteryTemperatureC: Float?,
    val thermalStatus: Int?,
    val thermalLabel: String,
    val systemLowMemory: Boolean,
    val lowMemoryThresholdMb: Long
) {
    val usedRamMb: Long
        get() = (totalRamMb - availableRamMb).coerceAtLeast(0)

    val ramUsagePercent: Int
        get() = if (totalRamMb > 0) {
            ((usedRamMb * 100) / totalRamMb).toInt().coerceIn(0, 100)
        } else 0
}
