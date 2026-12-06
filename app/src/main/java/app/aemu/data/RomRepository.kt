package app.aemu.data

import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * MIUI 官方 ROM 仓库（https://roms.miuier.com）的数据接口封装。
 *
 * 该站点是 Nuxt SPA，页面数据来自 api.miuier.com：
 *  - 机型列表: https://api.miuier.com/api/v1/devices.json  -> { mi:[...], redmi:[...], poco:[...] }
 *  - 机型 ROM:  https://api.miuier.com/api/v3/devices/<code>.json -> { name:{zh,en}, android:[...], branches:[...] }
 *  - 刷机包下载: https://bkt-sgp-miui-ota-update-alisgp.oss-ap-southeast-1.aliyuncs.com/<miui>/<文件名>
 *
 * 下载链接由前端 JS 的 `Y=(e,t)=>`${OSS_BUCKET}/${e}/${t}` 构造：第一个参数是 ROM 条目的
 * `miui`（如 ICS24.0），第二个是 `recovery`/`fastboot` 文件名。我们只取 recovery 卡刷包（ZIP）。
 */
object RomRepository {
    private const val DEVICES_URL = "https://api.miuier.com/api/v1/devices.json"
    private const val DEVICE_API = "https://api.miuier.com/api/v3/devices/%s.json"
    private const val OSS_BUCKET = "https://bkt-sgp-miui-ota-update-alisgp.oss-ap-southeast-1.aliyuncs.com"

    /** 机型分类：字段名为 v1 devices.json 的顶层 key。 */
    data class Device(val code: String, val nameZh: String, val nameEn: String)
    data class Group(val title: String, val devices: List<Device>)

    /** 一个可下载的 ROM（只取 recovery 卡刷 ZIP）。 */
    data class Rom(
        val branch: String,     // 分支名（中国大陆正式版 / 开发版 …）
        val miui: String,       // MIUI 版本，如 ICS24.0 / 4.12.5
        val bigver: String,     // MIUI V4 / MIUI 6 …
        val android: String,    // Android 版本，如 4.0
        val release: String,    // 发布日期
        val fileName: String,   // recovery 文件名
        val url: String,        // 完整下载链接
    )

    private fun get(url: String, timeout: Int = 20000): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = timeout
        conn.readTimeout = timeout
        conn.instanceFollowRedirects = true
        conn.setRequestProperty("User-Agent", "SwiftDroid-VM/1.5")
        conn.setRequestProperty("Accept", "application/json")
        try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw Exception("HTTP $code")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    /** 抓取全部分组机型。 */
    fun loadDevices(): List<Group> {
        val root = JSONObject(get(DEVICES_URL))
        val groups = ArrayList<Group>()
        val titles = mapOf(
            "mi" to "小米手机", "mise" to "小米 SE", "micc" to "小米 Civi",
            "minote" to "小米 Note", "mimax" to "小米 Max", "mimix" to "小米 MIX",
            "mipad" to "小米平板", "micivi" to "小米 Civi", "mia" to "小米 A",
            "miothers" to "其它小米", "rm" to "Redmi 数字系列", "rmnote" to "Redmi Note",
            "rmk" to "Redmi K 系列", "rmpad" to "Redmi 平板", "rmothers" to "其它 Redmi",
            "pococ" to "POCO C 系列", "pocof" to "POCO F 系列", "pocom" to "POCO M 系列",
            "pocox" to "POCO X 系列",
        )
        val keys = root.keys().asSequence().toList()
        for (key in keys) {
            val arr = root.optJSONArray(key) ?: continue
            val list = ArrayList<Device>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val code = o.optString("code").ifEmpty { continue }.toString()
                list += Device(
                    code = code,
                    nameZh = o.optString("zh-cn", code),
                    nameEn = o.optString("en-us", code),
                )
            }
            if (list.isNotEmpty()) {
                groups += Group(titles[key] ?: key.uppercase(Locale.ROOT), list)
            }
        }
        return groups
    }

    /** 抓取某机型的全部 recovery 卡刷包，按分支展开。 */
    fun loadRoms(code: String): List<Rom> {
        val root = JSONObject(get(String.format(DEVICE_API, code)))
        val branches = root.optJSONArray("branches") ?: return emptyList()
        val out = ArrayList<Rom>()
        for (i in 0 until branches.length()) {
            val b = branches.optJSONObject(i) ?: continue
            val branchName = b.optJSONObject("name")?.optString("zh")?.ifEmpty { null }
                ?: b.optJSONObject("name")?.optString("en") ?: code
            val roms = b.optJSONArray("roms") ?: continue
            for (j in 0 until roms.length()) {
                val r = roms.optJSONObject(j) ?: continue
                val file = r.optString("recovery")
                if (file.isNullOrEmpty() || !file.endsWith(".zip", ignoreCase = true)) continue
                val miui = r.optString("miui")
                out += Rom(
                    branch = branchName,
                    miui = miui,
                    bigver = r.optString("bigver"),
                    android = r.optString("android"),
                    release = r.optString("release"),
                    fileName = file,
                    url = "$OSS_BUCKET/$miui/$file",
                )
            }
        }
        return out
    }

    /**
     * 下载 ROM 到指定文件，回调进度。支持通过 checkCancelled 取消。
     */
    fun download(url: String, target: File, onProgress: (downloaded: Long, total: Long) -> Unit, checkCancelled: () -> Boolean = { false }): File {
        var current = url
        var redirects = 0
        while (true) {
            val conn = URL(current).openConnection() as HttpURLConnection
            conn.connectTimeout = 20000
            conn.readTimeout = 40000
            conn.instanceFollowRedirects = true
            conn.setRequestProperty("User-Agent", "SwiftDroid-VM/1.5")
            val code = conn.responseCode
            if (code in listOf(HttpURLConnection.HTTP_MOVED_PERM, HttpURLConnection.HTTP_MOVED_TEMP, 307, 308)) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (!loc.isNullOrEmpty() && redirects < 5) { current = loc; redirects++; continue }
            }
            if (code != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                throw Exception("HTTP $code")
            }
            val total = conn.contentLengthLong
            var downloaded = 0L
            try {
                target.parentFile?.mkdirs()
                conn.inputStream.use { input ->
                    FileOutputStream(target).use { out ->
                        val buf = ByteArray(64 * 1024)
                        var n: Int
                        while (input.read(buf).also { n = it } != -1) {
                            if (checkCancelled()) { out.flush(); throw InterruptedException("cancelled") }
                            out.write(buf, 0, n)
                            downloaded += n
                            onProgress(downloaded, total)
                        }
                        out.flush()
                    }
                }
            } finally {
                conn.disconnect()
            }
            return target
        }
    }
}
