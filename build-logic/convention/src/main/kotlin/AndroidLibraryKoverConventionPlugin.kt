import com.football.convention.configureKover
import org.gradle.api.Plugin
import org.gradle.api.Project

class AndroidLibraryKoverConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlinx.kover")
            }
            configureKover()
        }
    }
}
