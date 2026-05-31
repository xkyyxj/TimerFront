package org.serpent.timer_front.net

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.serialization.json.Json
import org.serpent.timer_front.common.constant.ConstantValue
import org.serpent.timer_front.setting.SettingsFactory
import io.ktor.client.plugins.*

/**
 * 网络服务单例类，封装 Ktor HTTP 客户端
 */
object NetService {

    val client = HttpClient {
        // 安装内容协商插件，用于 JSON 序列化/反序列化
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true // 忽略 JSON 中未知字段，增强健壮性
            })
        }
    }

    init {
        // 使用拦截器动态注入 Token
        client.plugin(HttpSend).intercept { request ->
            val token = SettingsFactory.getToken()
            if (!token.isNullOrBlank() && !request.headers.contains(HttpHeaders.Authorization)) {
                request.header(HttpHeaders.Authorization, "Bearer $token")
            }
            execute(request)
        }
    }

    /**
     * 发送 GET 请求
     * @param url 请求地址
     * @param params URL 参数
     * @param headers 请求头
     * @return 返回反序列化后的对象
     */
    suspend inline fun <reified T> get(
        url: String,
        params: Map<String, String>? = null,
        headers: Map<String, String>? = null
    ): T {
        return client.get(ConstantValue.BASE_URL + url) {
            headers?.forEach { (key, value) ->
                header(key, value)
            }
            params?.forEach { (key, value) ->
                parameter(key, value)
            }
        }.body()
    }

    /**
     * 发送 POST 请求
     * @param url 请求地址
     * @param body 请求体，支持任意可序列化对象
     * @param headers 请求头
     * @return 返回反序列化后的对象
     */
    suspend inline fun <reified T, reified B> post(
        url: String,
        body: B? = null,
        headers: Map<String, String>? = null
    ): T {
        return client.post(ConstantValue.BASE_URL + url) {
            contentType(ContentType.Application.Json)
            headers?.forEach { (key, value) ->
                header(key, value)
            }
            if (body != null) {
                setBody(body)
            }
        }.body()
    }

    /**
     * 获取字符串响应的原始方法（保留并完善）
     */
    suspend fun getByStringResponse(url: String, authToken: String? = null): String {
        return client.get(ConstantValue.BASE_URL + url) {
            if (authToken != null) {
                header(HttpHeaders.Authorization, "Bearer $authToken")
            }
        }.bodyAsText()
    }

    /**
     * 发送 Multipart 文件上传请求
     * @param url 请求地址
     * @param fileBytes 文件字节数组
     * @param fileName 文件名
     * @param fieldName 表单字段名
     * @return 返回反序列化后的对象
     */
    suspend inline fun <reified T> postMultipart(
        url: String,
        fileBytes: ByteArray,
        fileName: String,
        fieldName: String = "file"
    ): T {
        return client.submitFormWithBinaryData(
            url = ConstantValue.BASE_URL + url,
            formData = formData {
                append(fieldName, fileBytes, Headers.build {
                    append(HttpHeaders.ContentType, "image/*")
                    append(HttpHeaders.ContentDisposition, "filename=\"$fileName\"")
                })
            }
        ).body()
    }
}
