package com.Sjshi763.old.phone.see

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import java.security.MessageDigest
import java.util.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

object MihoyoApi {
    private val client = OkHttpClient()
    private val gson = Gson()

    // Salts from reference project
    private const val SALT_CN = "xV8v4Qu54lUKrEYFZkJhB8cuOh9Asafs" // X4 salt for miyoushe
    private const val SALT_OS = "okr4obncj8bw5a65hbnn5oo6ixjc3l9w" // OSX6 salt for hoyolab

    /**
     * 生成 DS 签名
     * 对应参考项目 URLRequestHelper.getDS 逻辑
     */
    fun getDS(query: String = "", body: String = "", isOverseas: Boolean = false): String {
        val salt = if (isOverseas) SALT_OS else SALT_CN
        val t = (System.currentTimeMillis() / 1000).toString()
        val r = (Random().nextInt(100000) + 100000).toString()
        
        // 核心公式: md5("salt=$salt&t=$t&r=$r&b=$body&q=$query")
        val mainStr = "salt=$salt&t=$t&r=$r&b=$body&q=$query"
        val ds = md5(mainStr)
        return "$t,$r,$ds"
    }

    private fun md5(input: String): String {
        val md = MessageDigest.getInstance("MD5")
        val bytes = md.digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * 获取原神体力 (CN)
     */
    suspend fun getGenshinDailyNote(uid: String, server: String, cookie: String): MiHoYoResponse<GenshinDailyNote>? = withContext(Dispatchers.IO) {
        val url = "https://api-takumi-record.mihoyo.com/game_record/app/genshin/api/dailyNote"
        val query = "role_id=$uid&server=$server"
        val fullUrl = "$url?$query"
        
        val request = Request.Builder()
            .url(fullUrl)
            .addHeader("Cookie", cookie)
            .addHeader("DS", getDS(query = query))
            .addHeader("x-rpc-app_version", "2.40.1")
            .addHeader("x-rpc-client_type", "5")
            .addHeader("X-Requested-With", "com.mihoyo.hyperion")
            .addHeader("Referer", "https://webstatic.mihoyo.com")
            .build()

        executeRequest<GenshinDailyNote>(request)
    }

    /**
     * 获取星铁体力 (CN)
     */
    suspend fun getStarRailDailyNote(uid: String, server: String, cookie: String): MiHoYoResponse<StarRailDailyNote>? = withContext(Dispatchers.IO) {
        val url = "https://api-takumi-record.mihoyo.com/game_record/app/hkrpg/api/note"
        val query = "role_id=$uid&server=$server"
        val fullUrl = "$url?$query"

        val request = Request.Builder()
            .url(fullUrl)
            .addHeader("Cookie", cookie)
            .addHeader("DS", getDS(query = query))
            .addHeader("x-rpc-app_version", "2.40.1")
            .addHeader("x-rpc-client_type", "5")
            .addHeader("X-Requested-With", "com.mihoyo.hyperion")
            .addHeader("Referer", "https://webstatic.mihoyo.com")
            .build()

        executeRequest<StarRailDailyNote>(request)
    }

    /**
     * 获取绝区零体力 (CN)
     */
    suspend fun getZZZDailyNote(uid: String, server: String, cookie: String): MiHoYoResponse<ZZZDailyNote>? = withContext(Dispatchers.IO) {
        val url = "https://api-takumi-record.mihoyo.com/event/game_record_zzz/api/zzz/note"
        val query = "role_id=$uid&server=$server"
        val fullUrl = "$url?$query"

        val request = Request.Builder()
            .url(fullUrl)
            .addHeader("Cookie", cookie)
            .addHeader("DS", getDS(query = query))
            .addHeader("x-rpc-app_version", "2.40.1")
            .addHeader("x-rpc-client_type", "5")
            .addHeader("X-Requested-With", "com.mihoyo.hyperion")
            .addHeader("Referer", "https://webstatic.mihoyo.com")
            .build()

        executeRequest<ZZZDailyNote>(request)
    }

    private inline fun <reified T> executeRequest(request: Request): MiHoYoResponse<T>? {
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string() ?: return null
                val type = TypeToken.getParameterized(MiHoYoResponse::class.java, T::class.java).type
                gson.fromJson(body, type)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
