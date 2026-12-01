package xyz.hlovet.portal.prototype

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 校验媒体授权边界，以及聊天和媒体共享的 API 地址解析规则。 */
class NativeMediaAuthorizationTest {
    /** 只去掉路径末尾的 /api，不误改子域、单标签主机、端口和代理前缀。 */
    @Test
    fun apiParentPreservesHostPortAndGatewayPath() {
        // 同时覆盖 PC 的去前缀规则、局域网单标签主机及未配置 /api 的预览来源。
        assertEquals("https://api.example:8443/gateway", nativeApiParentUrl("https://api.example:8443/gateway/api/"))
        assertEquals("https://api.example:8443", nativeApiParentUrl("https://api.example:8443"))
        assertEquals("http://api", nativeApiParentUrl("http://api/"))
        assertEquals("http://10.0.2.2:3001", nativeApiParentUrl("http://10.0.2.2:3001/api"))
        assertEquals("https://portal.example/api-proxy", nativeApiParentUrl("https://portal.example/api-proxy"))
    }

    /** 验证带接口前缀的资源由 API 域名提供，并保留原有媒体来源。 */
    @Test
    fun mediaPathsUseTheConfiguredApiServer() {
        // 同一媒体路径可由不同接口环境提供，带前缀和不带前缀的版本解析到同一地址。
        val api = "https://api.example:8443/gateway/api"
        val attachmentUrl = "https://api.example:8443/gateway/api/anonymous-topics/attachments/3/download"
        assertEquals(attachmentUrl, nativeMediaUrl("/api/anonymous-topics/attachments/3/download", api))
        assertEquals(attachmentUrl, nativeMediaUrl("/anonymous-topics/attachments/3/download", api))
        // 外部媒体保留其域名，协议相对地址以 HTTPS 打开。
        assertEquals("https://assets.example/image.webp", nativeMediaUrl("//assets.example/image.webp", api))
    }

    @Test
    fun onlyTheApiOriginMayReceiveAccountCredentials() {
        val api = "https://portal.example/api"
        assertTrue(nativeMediaMayReceiveToken("https://portal.example/api/articles/attachments/1/download", api))
        assertTrue(nativeMediaMayReceiveToken("https://PORTAL.example:443/images/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("https://images.example/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("https://portal.example.evil.test/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("https://portal.example:8443/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("http://portal.example/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("https://portal.example@evil.test/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("not a URL", api))
    }

    @Test
    fun localPreviewUsesItsExactOriginAndPort() {
        val api = "http://10.0.2.2:3001"
        assertTrue(nativeMediaMayReceiveToken("http://10.0.2.2:3001/articles/attachments/1/download", api))
        assertFalse(nativeMediaMayReceiveToken("http://10.0.2.2:3000/photo.jpg", api))
        assertFalse(nativeMediaMayReceiveToken("https://10.0.2.2:3001/photo.jpg", api))
    }
}
