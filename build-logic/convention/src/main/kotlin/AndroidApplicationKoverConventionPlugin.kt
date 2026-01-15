import com.football.convention.configureKover
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidApplicationKoverConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlinx.kover")
            }
            configureKover()
        }
    }
}
