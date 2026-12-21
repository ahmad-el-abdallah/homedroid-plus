package dev.homedroid

import org.junit.Assert.*
import org.junit.Test

class DebianCoreTest {
    @Test fun imageIsPinnedByDigest() {
        assertTrue(Regex("^debian@sha256:[0-9a-f]{64}$").matches(DebianCore.IMAGE))
    }

    @Test fun aptRunsAsRootUnderProot() {
        assertTrue(DebianCore.APT_CONF.contains("APT::Sandbox::User \"root\""))
    }

    @Test fun functionOpensShellOrRunsArguments() {
        val rc = DebianCore.rcFunction("OPEN", "RUN")
        assertTrue(rc.startsWith("debian() {"))
        assertTrue(rc.contains("if [ \$# -eq 0 ]; then OPEN; else RUN \"\$@\"; fi"))
    }

    @Test fun missingDebianExplainsItself() {
        val rc = DebianCore.rcFunction(null, null)
        assertTrue(rc.contains("not installed yet"))
        assertFalse(rc.contains("\$@"))
    }
}
