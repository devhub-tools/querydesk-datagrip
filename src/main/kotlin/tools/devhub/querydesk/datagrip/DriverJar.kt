package tools.devhub.querydesk.datagrip

import com.intellij.database.dataSource.DatabaseDriverManager
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.vfs.VfsUtilCore
import com.intellij.util.ui.classpath.SingleRootClasspathElement
import java.nio.file.Files
import java.nio.file.Path

/**
 * Points the QueryDesk driver definitions at the driver jar this plugin ships. Their XML can't
 * name it, since where the plugin is installed is only known at runtime.
 */
object DriverJar {
  private val LOG = logger<DriverJar>()

  /**
   * Attaches the jar to every QueryDesk driver that lacks it. False when the jar isn't there.
   * Locked: project open runs it from two threads at once, and DataGrip's classpath setter isn't thread-safe.
   */
  @Synchronized
  fun attach(): Boolean {
    // this class is in <plugin>/lib/, and the driver is in <plugin>/driver/
    val jar = PathManager.getJarPathForClass(DriverJar::class.java)
      ?.let { Path.of(it).parent.resolveSibling("driver/querydesk-jdbc.jar") }
    if (jar == null || !Files.isRegularFile(jar)) {
      LOG.warn("QueryDesk's JDBC driver isn't at ${jar ?: "the plugin's driver folder"}, so QueryDesk data sources can't connect")
      return false
    }

    val url = VfsUtilCore.pathToUrl(jar.toString())
    val manager = DatabaseDriverManager.getInstance()
    for (driver in manager.drivers.filter { it.id.startsWith("querydesk-") }) {
      if (driver.additionalClasspathElements.any { it.classesRootUrls.contains(url) }) continue
      driver.additionalClasspathElements = listOf(SingleRootClasspathElement(url))
      manager.updateDriver(driver)
    }
    return true
  }
}
