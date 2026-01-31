package com.football.convention

import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.CommonExtension
import com.android.build.api.dsl.ProductFlavor

@Suppress("EnumEntryName")
enum class FlavorDimension {
    contentType
}

// The content for the app can either come from local static data which is useful for demo
// purposes, or from a production backend server which supplies up-to-date, real content.
// These two product flavors reflect this behaviour.
@Suppress("EnumEntryName")
enum class NiaFlavor(val dimension: FlavorDimension, val applicationIdSuffix: String? = null) {
    prod(FlavorDimension.contentType),

}

fun configureFlavors(
    commonExtension: CommonExtension,
    flavorConfigurationBlock: ProductFlavor.(flavor: NiaFlavor) -> Unit = {}
) {
    if (commonExtension is ApplicationExtension) {
        commonExtension.apply {
            flavorDimensions += FlavorDimension.contentType.name
            productFlavors {
                NiaFlavor.values().forEach {
                    create(it.name) {
                        dimension = it.dimension.name
                        flavorConfigurationBlock(this, it)
                        if (it.applicationIdSuffix != null) {
                            applicationIdSuffix = it.applicationIdSuffix
                        }
                    }
                }
            }
        }
    } else if (commonExtension is com.android.build.api.dsl.LibraryExtension) {
        commonExtension.apply {
            flavorDimensions += FlavorDimension.contentType.name
            productFlavors {
                NiaFlavor.values().forEach {
                    create(it.name) {
                        dimension = it.dimension.name
                        flavorConfigurationBlock(this, it)
                    }
                }
            }
        }
    }
}
