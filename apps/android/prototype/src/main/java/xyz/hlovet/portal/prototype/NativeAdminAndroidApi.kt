package xyz.hlovet.portal.prototype

import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL

/** 保存待上传安装包的临时文件信息，避免把大 APK 作为 ByteArray 常驻内存。 */
internal data class NativeAndroidReleaseUpload(
    val name: String,
    val mimeType: String,
    val file: File,
)

/** 表示服务端返回的 Android 安装包版本及其安装页元数据。 */
internal data class NativeAndroidRelease(
    val id: Int,
    val versionName: String,
    val versionCode: Int,
    val channel: String,
    val originalName: String,
    val fileName: String,
    val sizeBytes: Long,
    val sha256: String,
    val apkUrl: String,
    val releaseNotes: List<String>,
    val isActive: Boolean,
    val uploadedBy: String,
    val createdAt: String,
    val updatedAt: String,
)

/** 封装 Android 安装包公开读取与超级管理员版本管理接口。 */
internal object NativeAdminAndroidApi {
    private const val DEFAULT_BASE_URL = "https://5200918.xyz/api"

    private val baseUrl: String
        get() = BuildConfig.API_BASE_URL.trimEnd('/').ifBlank { DEFAULT_BASE_URL }

    /** 读取安装页公开展示的当前版本，不要求管理员会话。
     * @return 当前启用版本；服务端尚无启用记录时为空。
     */
    fun latest(): NativeAndroidRelease? {
        val response = request("/android-releases/latest", null) as JSONObject
        return response.optJSONObject("release")?.toRelease()
    }

    /** 读取当前超级管理员可见的安装包版本列表。
     * @param accessToken 超级管理员访问令牌。
     * @return 服务端保存的安装包版本列表。
     */
    fun list(accessToken: String): List<NativeAndroidRelease> = request("/android-releases", accessToken).toReleases()

    /** 上传 Android 安装包并返回服务端保存的版本记录。
     * @param accessToken 超级管理员访问令牌。
     * @param file 已复制到应用缓存的 APK 文件及原始名称。
     * @param versionName 安装包版本名称。
     * @param versionCode 安装包单调递增的版本编码。
     * @param channel 发布通道；空值按稳定版处理。
     * @param notes 发布说明文本。
     * @param activate 是否在上传后立即设为安装页当前版本。
     * @return 服务端保存并回显的版本记录。
     */
    fun upload(accessToken: String, file: NativeAndroidReleaseUpload, versionName: String, versionCode: Int, channel: String, notes: String, activate: Boolean): NativeAndroidRelease {
        // 以 multipart 发送安装包和版本元数据，文件内容使用固定缓冲区流式写入。
        val boundary = "----HlovetAndroidRelease${System.currentTimeMillis()}"
        val connection = (URL(baseUrl + "/android-releases").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 90_000
            doOutput = true
            setChunkedStreamingMode(64 * 1024)
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Authorization", "Bearer $accessToken")
            setRequestProperty("User-Agent", NativeAuthApi.USER_AGENT)
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
        }
        return try {
            BufferedOutputStream(connection.outputStream).use { output ->
                writePart(output, boundary, "versionName", versionName)
                writePart(output, boundary, "versionCode", versionCode.toString())
                writePart(output, boundary, "channel", channel.ifBlank { "stable" })
                writePart(output, boundary, "releaseNotes", notes)
                writePart(output, boundary, "activate", activate.toString())
                val safeName = file.name.replace("\"", "").replace("\r", "").replace("\n", "")
                output.write("--$boundary\r\n".toByteArray())
                output.write("Content-Disposition: form-data; name=\"file\"; filename=\"$safeName\"\r\n".toByteArray())
                output.write("Content-Type: application/vnd.android.package-archive\r\n\r\n".toByteArray())
                // 服务器允许 120 MB 安装包，不能将整个文件一次性复制到内存。
                FileInputStream(file.file).use { input -> input.copyTo(output, 64 * 1024) }
                output.write("\r\n--$boundary--\r\n".toByteArray())
            }
            parseObjectResponse(connection, nativePhrase("安装包上传失败", "Package upload failed")) .toRelease()
        } finally {
            connection.disconnect()
        }
    }

    /** 将指定版本设为安装页使用的当前版本并返回服务端回显。
     * @param accessToken 超级管理员访问令牌。
     * @param id 待激活的服务端版本记录编号。
     * @return 更新后的当前版本记录。
     */
    fun activate(accessToken: String, id: Int): NativeAndroidRelease = request("/android-releases/$id/activate", accessToken, "PATCH", JSONObject()).toRelease()

    /** 删除指定版本及其服务器文件，删除结果由 HTTP 状态确认。
     * @param accessToken 超级管理员访问令牌。
     * @param id 待删除的服务端版本记录编号。
     */
    fun delete(accessToken: String, id: Int) {
        request("/android-releases/$id", accessToken, "DELETE", null)
    }

    /** 将安装包相对地址解析为生产 API 下的完整下载地址。
     * @param path 服务端返回的相对路径或完整 URL。
     * @return 可供系统下载器打开的完整地址。
     */
    fun resolveUrl(path: String): String = if (path.startsWith("http")) path else baseUrl + "/" + path.trimStart('/')

    /** 写入 multipart 的文本字段，字段顺序与服务端 DTO 保持一致。
     * @param output multipart 请求输出流。
     * @param boundary 当前请求使用的分隔符。
     * @param name 服务端 DTO 字段名。
     * @param value 字段的 UTF-8 文本值。
     */
    private fun writePart(output: BufferedOutputStream, boundary: String, name: String, value: String) {
        output.write("--$boundary\r\n".toByteArray())
        output.write("Content-Disposition: form-data; name=\"$name\"\r\n\r\n".toByteArray())
        output.write(value.toByteArray(Charsets.UTF_8))
        output.write("\r\n".toByteArray())
    }

    /** 调用 Android 版本管理接口并解析 JSON；失败时保留 HTTP 状态供页面反馈。
     * @param path 相对于 API 根地址的接口路径。
     * @param accessToken 可选访问令牌；为空时发送公开请求。
     * @param method HTTP 方法。
     * @param body 可选的 JSON 请求体。
     * @return 服务端返回的 JSON 对象或数组。
     */
    private fun request(path: String, accessToken: String?, method: String = "GET", body: JSONObject? = null): Any {
        // 统一设置认证和 JSON 请求头，避免列表、激活、删除接口各自维护一套连接逻辑。
        val connection = (URL(baseUrl + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 12_000
            readTimeout = 30_000
            setRequestProperty("Accept", "application/json")
            if (!accessToken.isNullOrBlank()) {
                setRequestProperty("Authorization", "Bearer $accessToken")
            }
            setRequestProperty("User-Agent", NativeAuthApi.USER_AGENT)
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
        }
        return try {
            if (body != null) connection.outputStream.bufferedWriter().use { it.write(body.toString()) }
            parseResponse(connection, nativePhrase("安装包请求失败", "Package request failed"))
        } finally {
            connection.disconnect()
        }
    }

    /** 将响应限定为 JSON 对象，防止错误的数据形状进入版本记录解析。
     * @param connection 已收到响应的 HTTP 连接。
     * @param fallback 服务端未提供错误消息时显示的本地化提示。
     * @return 响应 JSON 对象。
     */
    private fun parseObjectResponse(connection: HttpURLConnection, fallback: String): JSONObject {
        // 上传成功必须返回对象，数组或空响应都属于协议错误。
        val result = parseResponse(connection, fallback)
        return result as? JSONObject ?: throw IllegalStateException(nativePhrase("服务器返回的安装包数据格式不正确。", "The server returned an invalid package response."))
    }

    /** 读取 HTTP 响应并按根节点形状解析 JSON；非 2xx 响应优先使用服务端消息。
     * @param connection 已收到响应的 HTTP 连接。
     * @param fallback 服务端未提供错误消息时显示的本地化提示。
     * @return 解析后的 JSON 对象或数组。
     */
    private fun parseResponse(connection: HttpURLConnection, fallback: String): Any {
        // 先选择成功或错误流，再统一处理状态码和响应体，避免吞掉服务端诊断信息。
        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
        if (status !in 200..299) {
            val message = runCatching { JSONObject(body).optString("message") }.getOrNull().orEmpty()
            throw IllegalStateException(message.ifBlank { "$fallback（HTTP $status）。" })
        }
        return when {
            body.trimStart().startsWith("[") -> JSONArray(body)
            body.isBlank() -> JSONObject()
            else -> JSONObject(body)
        }
    }

    /** 将对象响应转换为安装包版本模型。
     * @return 对象中对应的安装包版本。
     */
    private fun Any.toRelease(): NativeAndroidRelease = (this as JSONObject).toRelease()

    /** 从 JSON 对象读取版本字段和服务端回显信息。
     * @return 按服务端响应字段构建的安装包版本。
     */
    private fun JSONObject.toRelease(): NativeAndroidRelease {
        val uploader = optJSONObject("uploadedBy")
        return NativeAndroidRelease(
            id = optInt("id"),
            versionName = optString("versionName"),
            versionCode = optInt("versionCode"),
            channel = optString("channel", "stable"),
            originalName = optString("originalName"),
            fileName = optString("fileName"),
            sizeBytes = optLong("sizeBytes"),
            sha256 = optString("sha256"),
            apkUrl = optString("apkUrl"),
            releaseNotes = optJSONArray("releaseNotes").toStrings(),
            isActive = optBoolean("isActive"),
            uploadedBy = uploader?.optString("username").orEmpty(),
            createdAt = optString("createdAt"),
            updatedAt = optString("updatedAt"),
        )
    }

    /** 读取发布说明数组，兼容服务端缺省或空值。
     * @return 发布说明列表；字段缺省或为空时返回空列表。
     */
    private fun JSONArray?.toStrings(): List<String> = buildList {
        if (this@toStrings == null) return@buildList
        for (index in 0 until length()) add(optString(index))
    }

    /** 将列表响应转换为安装包版本集合。
     * @return 数组中的安装包版本列表。
     */
    private fun Any.toReleases(): List<NativeAndroidRelease> = (this as JSONArray).toReleases()

    /** 按数组顺序解析每个有效的安装包版本对象。
     * @return 忽略非对象元素后保留的安装包版本列表。
     */
    private fun JSONArray.toReleases(): List<NativeAndroidRelease> = buildList { for (index in 0 until length()) add(optJSONObject(index)?.toRelease() ?: continue) }
}
