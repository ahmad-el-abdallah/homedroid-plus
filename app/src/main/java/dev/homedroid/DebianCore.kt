package dev.homedroid

/** Pure pieces of the optional Debian userland (see [Debian]). */
object DebianCore {
    /** Pinned by digest, as the catalog rules require (bookworm-slim, multi-arch index). Oci.parse drops the tag, so none is written. */
    const val IMAGE = "debian@sha256:8fc23199a66929a35c183c2592c022cd5a99f07fd512fc0e1b9cee4b7329fe2c"

    /** apt drops to the `_apt` user to download, which proot can't do. */
    const val APT_CONF = "APT::Sandbox::User \"root\";\n"
    const val APT_CONF_PATH = "etc/apt/apt.conf.d/99homedroid"

    /**
     * The `debian` shell function: no arguments opens a login shell, arguments run as a command
     * (so `ssh -t phone debian apt update` works). A function, like `torrent`, not an alias.
     * [shell] and [run] are command prefixes ([Debian.shellPrefix]); null means not installed.
     */
    fun rcFunction(shell: String?, run: String?): String =
        if (shell == null || run == null) "debian() { echo \"Debian is not installed yet: install it from Terminal & SSH in the dashboard.\"; }\n"
        else "debian() { if [ \$# -eq 0 ]; then $shell; else $run \"\$@\"; fi; }\n"
}
