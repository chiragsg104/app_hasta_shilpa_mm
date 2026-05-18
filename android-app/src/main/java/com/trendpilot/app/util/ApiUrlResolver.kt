package com.trendpilot.app.util

import com.trendpilot.app.BuildConfig

object ApiUrlResolver {
    fun resolve(pathOrUrl: String): String {
        val p = pathOrUrl.trim()
        if (p.startsWith("http://") || p.startsWith("https://")) return p
        val apiBase = BuildConfig.API_BASE_URL.trimEnd('/')
        val origin = apiBase.substringBeforeLast("/api").ifBlank { apiBase }
        val path = if (p.startsWith("/")) p else "/$p"
        return origin + path
    }
}
