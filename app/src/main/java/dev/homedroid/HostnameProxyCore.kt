package dev.homedroid

/**
 * The Caddy site that lets `http://<name>.local/` (port 80, via the Standard ports root feature,
 * which maps 80 to Caddy's 8080) open the dashboard instead of the ~/www page. Pure text rules for
 * [HostnameProxy]; the name is the one the "Local hostname (mDNS)" module announces.
 */
object HostnameProxyCore {
    const val SNIPPET = "homedroid-hostname.caddy"
    const val DEFAULT_NAME = "homedroid"
    const val APP_ID = "hostname"

    /** A single DNS label: letters, digits and hyphens, not starting or ending with a hyphen. */
    fun validName(n: String) =
        n.length in 1..63 && n.all { it in 'a'..'z' || it in '0'..'9' || it == '-' } && !n.startsWith("-") && !n.endsWith("-")

    /** The configured name (first line of the module's name file), or the default when it is missing or invalid. */
    fun name(fileText: String?): String =
        fileText?.lineSequence()?.firstOrNull()?.trim()?.lowercase()?.takeIf(::validName) ?: DEFAULT_NAME

    /** True when [caddyfile] already has its own site for this host, which would clash with ours. */
    fun hasOwnSite(caddyfile: String, name: String) =
        Regex("""(?m)^\s*(?:https?://)?${Regex.escape(name)}\.local\b""").containsMatchIn(caddyfile)

    fun snippet(name: String, dashboardPort: Int = 8800, webPort: Int = 8080): String = """
        |# Managed by Homedroid: opens the dashboard at http://$name.local/ . Changes here are overwritten.
        |http://$name.local:$webPort {
        |	reverse_proxy 127.0.0.1:$dashboardPort {
        |		# Caddy connects from loopback; pass the real visitor for the dashboard's rate limits.
        |		header_up Cf-Connecting-Ip {remote_host}
        |	}
        |}
    """.trimMargin() + "\n"
}
