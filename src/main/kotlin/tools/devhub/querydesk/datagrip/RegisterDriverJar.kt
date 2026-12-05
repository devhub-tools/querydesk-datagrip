package tools.devhub.querydesk.datagrip

import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.ProjectActivity

class RegisterDriverJar : ProjectActivity {
  override suspend fun execute(project: Project) {
    DriverJar.attach()
  }
}
