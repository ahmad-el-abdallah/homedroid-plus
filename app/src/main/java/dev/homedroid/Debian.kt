package dev.homedroid

import java.io.File

/**
 * An optional Debian userland next to Alpine, for `ssh phone` → `debian`. It is the official
 * Debian image pulled with [Oci] and run through the same proot as Alpine ([Alpine.command]).
 */
class Debian(private val paths: Paths, private val alpine: Alpine) {
    val root = File(paths.root, "debian")

    val installed get() = File(root, "etc/debian_version").exists()

    /** Pulls and prepares Debian if needed; [log] gets progress lines. Needs Alpine (proot support files, zstd). */
    @Synchronized
    fun ensure(log: (String) -> Unit, onProgress: ((Long, Long?) -> Unit)? = null) {
        if (installed) return
        alpine.ensure(log)
        val partial = File(paths.root, "debian.partial")
        alpine.removeGuestHost(partial)
        Oci(Oci.archFor(paths.libDir)).pull(DebianCore.IMAGE, partial, log, onProgress)
        alpine.prepareRootfs(partial)
        File(partial, DebianCore.APT_CONF_PATH).apply { parentFile?.mkdirs(); writeText(DebianCore.APT_CONF) }
        alpine.removeGuestHost(root)
        if (!partial.renameTo(root)) throw java.io.IOException("could not move Debian into place")
        log("Debian installed")
        alpine.refreshShellRc()
    }

    /** Shell command prefix running [argv] as root inside Debian ([Alpine.shellPrefix] for the same reasons). */
    fun shellPrefix(argv: List<String>): String {
        val env = alpine.processEnv().entries.joinToString(" ") { "${it.key}=${it.value}" }
        return "$env " + alpine.command(argv, rootfs = root, bindHome = true).joinToString(" ")
    }

    /** The `debian` function for the shell startup file. */
    fun rcFunction(): String =
        if (installed) DebianCore.rcFunction(shellPrefix(listOf("/bin/bash", "-l")), shellPrefix(emptyList()))
        else DebianCore.rcFunction(null, null)
}
