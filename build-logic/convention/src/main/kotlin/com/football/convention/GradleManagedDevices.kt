package com.football.convention

import com.android.build.api.dsl.CommonExtension

/**
 * Configure project for Gradle managed devices
 */
internal fun configureGradleManagedDevices(
    commonExtension: CommonExtension,
) {
    // TODO: Fix Gradle Managed Devices configuration for AGP 9.0
    /*
    val pixel4 = DeviceConfig("Pixel 4", 30, "aosp-atd")
    val pixel6 = DeviceConfig("Pixel 6", 31, "aosp")
    val pixelC = DeviceConfig("Pixel C", 30, "aosp-atd")

    val allDevices = listOf(pixel4, pixel6, pixelC)
    val ciDevices = listOf(pixel4, pixelC)

    val configureDevices: com.android.build.api.dsl.ManagedDevices.() -> Unit = {
        val devices = this.devices
        allDevices.forEach { deviceConfig ->
            val deviceName = deviceConfig.taskName
            if (devices.findByName(deviceName) == null) {
                devices.create(deviceName, ManagedVirtualDevice::class.java).apply {
                    device = deviceConfig.device
                    apiLevel = deviceConfig.apiLevel
                    systemImageSource = deviceConfig.systemImageSource
                }
            }
        }

        val groups = this.groups
        val ciGroup = groups.findByName("ci") ?: groups.create("ci")
        ciGroup.apply {
           ciDevices.forEach { deviceConfig ->
               targetDevices.add(devices.getByName(deviceConfig.taskName))
           }
        }
    }

    if (commonExtension is com.android.build.api.dsl.ApplicationExtension) {
        commonExtension.testOptions {
            managedDevices(configureDevices)
        }
    } else if (commonExtension is com.android.build.api.dsl.LibraryExtension) {
        commonExtension.testOptions {
            managedDevices(configureDevices)
        }
    } else if (commonExtension is com.android.build.gradle.TestExtension) {
        commonExtension.testOptions {
            // TestExtension from com.android.build.gradle might use a different ManagedDevices type?
            // If so, we can't share the lambda easily if types differ.
            // But let's assume they are compatible or use reflection/dynamic if needed.
            // For now, try casting or separate invalidation.
            managedDevices(configureDevices)
        }
    }
    */
}

private data class DeviceConfig(
    val device: String,
    val apiLevel: Int,
    val systemImageSource: String,
) {
    val taskName = buildString {
        append(device.lowercase().replace(" ", ""))
        append("api")
        append(apiLevel.toString())
        append(systemImageSource.replace("-", ""))
    }
}
