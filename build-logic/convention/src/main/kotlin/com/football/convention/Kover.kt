package com.football.convention

import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

internal fun Project.configureKover() {
    configure<KoverProjectExtension> {
        reports {
            total {
                xml {
                    onCheck.set(true)
                }
                html {
                    onCheck.set(true)
                }
            }
        }
    }
}
