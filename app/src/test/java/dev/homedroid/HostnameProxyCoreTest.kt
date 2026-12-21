package dev.homedroid

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HostnameProxyCoreTest {
    @Test fun nameFallsBackToDefault() {
        assertEquals("homedroid", HostnameProxyCore.name(null))
        assertEquals("homedroid", HostnameProxyCore.name(""))
        assertEquals("homedroid", HostnameProxyCore.name("bad name\n"))
        assertEquals("homedroid", HostnameProxyCore.name("-x"))
        assertEquals("my-phone", HostnameProxyCore.name("My-Phone\nignored"))
    }

    @Test fun snippetProxiesTheNamedHostToTheDashboard() {
        val s = HostnameProxyCore.snippet("my-phone")
        assertTrue("http://my-phone.local:8080 {" in s)
        assertTrue("reverse_proxy 127.0.0.1:8800" in s)
        assertTrue("header_up Cf-Connecting-Ip {remote_host}" in s)
    }

    @Test fun detectsAnExistingSiteForTheHost() {
        assertTrue(HostnameProxyCore.hasOwnSite("http://homedroid.local:8080 {\n}\n", "homedroid"))
        assertTrue(HostnameProxyCore.hasOwnSite("homedroid.local:8080 {\n}\n", "homedroid"))
        assertFalse(HostnameProxyCore.hasOwnSite(":8080 {\n\troot * /x\n}\n", "homedroid"))
        assertFalse(HostnameProxyCore.hasOwnSite("# homedroid.local is documented here\n:8080 {\n}\n", "homedroid"))
    }
}
