package dev.homedroid

import java.io.File

/**
 * Keeps Caddyfile.d/homedroid-hostname.caddy in step with the "Local hostname (mDNS)" module:
 * present while it is installed, gone otherwise, and Caddy restarted when it changes.
 */
class HostnameProxy(private val paths: Paths, private val alpine: Alpine, private val apps: Apps) {
    private val file = File(paths.caddyDir, HostnameProxyCore.SNIPPET)

    fun refresh(supervisor: Supervisor?) {
        val installed = apps.installed().any { it.id == HostnameProxyCore.APP_ID }
        val nameFile = File(alpine.root, "var/lib/homedroid-hostname/name")
        val name = HostnameProxyCore.name(runCatching { nameFile.readText() }.getOrNull())
        val caddyfile = runCatching { paths.caddyfile.readText() }.getOrNull()
        val want = installed && caddyfile != null && !HostnameProxyCore.hasOwnSite(caddyfile, name)
        var changed = false
        if (want) {
            val text = HostnameProxyCore.snippet(name)
            if (!file.isFile || file.readText() != text) {
                paths.caddyDir.mkdirs()
                val tmp = File(file.path + ".tmp")
                tmp.writeText(text)
                changed = tmp.renameTo(file)
            }
            Balancer.withImport(caddyfile!!)?.let { paths.caddyfile.writeText(it); changed = true }
        } else if (file.exists()) {
            changed = file.delete()
        }
        if (changed) supervisor?.daemons?.firstOrNull { it.spec.name == "caddy" }?.restart()
    }
}
