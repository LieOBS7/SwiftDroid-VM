package app.aemu.core

import android.net.LocalServerSocket
import android.net.LocalSocket
import android.net.LocalSocketAddress
import android.system.Os
import android.system.OsConstants
import java.io.File
import java.io.FileInputStream
import java.util.concurrent.ConcurrentHashMap

/**
 * Low memory killer вместо ядерного. Без него фоновые процессы гостя не умирают никогда: на Xiaomi 15
 * у S3 4.3 висело 35 app_process по 75–300 МБ, телефон уходил в своп, а `pm` отвечал по две минуты.
 *
 * Важность процессов (oom_adj, шкала −17…15) сообщает ActivityManager гостя:
 *  - до 4.3 — записью в /proc/<pid>/oom_adj; хост её не пускает (SELinux), прослойка гостя
 *    (native/guestshim) перенаправляет запись в FIFO /dev/aemu_oom строкой «\n<pid> a <adj>»;
 *  - 4.4+ — пакетами в сокет /dev/socket/lmkd (int big-endian: 1 = PROCPRIO pid uid adj, 2 = PROCREMOVE pid).
 * Когда памяти мало, убиваем самый неважный и самый толстый процесс, как это делал бы lowmemorykiller.
 */
/** [ramMb] > 0: guest RAM budget; background apps are killed when the guest's total RSS exceeds it.
 *  [marker] (e.g. "/images/<id>/"): qemu-user guest processes each have a host pid; their cmdline
 *  contains this path. Used to measure the WHOLE guest process tree, not only adj-reporting apps. */
class GuestLmk(
    private val root: File,
    private val lowRam: Boolean,
    private val log: (String) -> Unit,
    private val ramMb: Int = 0,
    private val marker: String = "",
) {
    private val adj = ConcurrentHashMap<Int, Int>()
    @Volatile private var running = false
    private var server: LocalServerSocket? = null
    private var bound: LocalSocket? = null
    private val fifo = File(root, "dev/aemu_oom")
    @Volatile var kills = 0
        private set

    fun start() {
        running = true
        runCatching {
            fifo.delete(); fifo.parentFile?.mkdirs()
            Os.mkfifo(fifo.absolutePath, "666".toInt(8))
            Os.chmod(fifo.absolutePath, "666".toInt(8))
            Thread({ readFifo() }, "lmk-fifo").apply { isDaemon = true; start() }
        }.onFailure { log("lmk: FIFO not created: $it") }
        runCatching { serveLmkd() }.onFailure { log("lmk: lmkd socket failed: $it") }
        Thread({ loop() }, "lmk").apply { isDaemon = true; start() }
    }

    fun stop() {
        running = false
        runCatching { server?.close() }; runCatching { bound?.close() }
        // разбудить читателя FIFO
        runCatching { File(fifo.absolutePath).appendText("\n") }
        adj.clear()
    }

    private fun readFifo() {
        // O_RDWR: открытие не ждёт писателя и чтение не получает EOF, когда писатели уходят
        val fd = Os.open(fifo.absolutePath, OsConstants.O_RDWR or OsConstants.O_CLOEXEC, 0)
        val buf = ByteArray(4096)
        val line = StringBuilder()
        FileInputStream(fd).use { input ->
            while (running) {
                val n = try { input.read(buf) } catch (_: Exception) { break }
                if (n <= 0) break
                for (i in 0 until n) {
                    val c = buf[i].toInt().toChar()
                    if (c == '\n') { parseLine(line.toString()); line.setLength(0) } else if (line.length < 64) line.append(c)
                }
                // значение приходит отдельным write() без «\n»: строку закрывает «\n» следующей записи
            }
        }
    }

    private fun parseLine(s: String) {
        val p = s.trim().split(' ').filter { it.isNotEmpty() }
        if (p.size < 3) return
        val pid = p[0].toIntOrNull() ?: return
        val v = p[2].toIntOrNull() ?: return
        adj[pid] = if (p[1] == "s") scoreToAdj(v) else v
    }

    /**
     * 7.0+ sends oom_score_adj (−1000…999, cached from 900), 4.4–6.0 the old −17…15 scale (cached from 9).
     * Taking a raw 700 ("previous app") for a cached process killed services and visible apps every few seconds.
     */
    private fun lmkdAdj(v: Int): Int = when {
        v in -17..16 -> v
        v < 0 -> -17
        v >= 900 -> CACHED + (v - 900) / 12
        else -> CACHED - 1
    }

    private fun scoreToAdj(score: Int) = if (score >= 1000) 15 else score * 17 / 1000

    private fun serveLmkd() {
        val sock = File(root, "dev/socket/lmkd")
        sock.parentFile?.mkdirs(); sock.delete()
        val ls = LocalSocket(LocalSocket.SOCKET_SEQPACKET)
        ls.bind(LocalSocketAddress(sock.absolutePath, LocalSocketAddress.Namespace.FILESYSTEM))
        runCatching { Os.chmod(sock.absolutePath, "666".toInt(8)) }
        bound = ls
        val s = LocalServerSocket(ls.fileDescriptor)
        server = s
        Thread({
            while (running) {
                val c = try { s.accept() } catch (_: Exception) { break }
                Thread({ lmkdClient(c) }, "lmkd-client").apply { isDaemon = true; start() }
            }
        }, "lmkd-accept").apply { isDaemon = true; start() }
    }

    private fun lmkdClient(c: LocalSocket) {
        val buf = ByteArray(256)
        try {
            val input = c.inputStream
            while (running) {
                val n = input.read(buf)
                if (n <= 0) break
                val bb = java.nio.ByteBuffer.wrap(buf, 0, n)
                if (n < 8) continue
                when (bb.int) {
                    1 -> if (n >= 16) { val pid = bb.int; bb.int; adj[pid] = lmkdAdj(bb.int) }
                    2 -> adj.remove(bb.int)
                }
            }
        } catch (_: Exception) {
        } finally { runCatching { c.close() } }
    }

    // ---------------------------------------------------------------- убийца

    private fun memAvailableMb(): Long = runCatching {
        File("/proc/meminfo").useLines { l -> l.first { it.startsWith("MemAvailable:") } }
            .split(Regex("\\s+"))[1].toLong() / 1024
    }.getOrDefault(Long.MAX_VALUE)

    private fun rssMb(pid: Int): Long = runCatching {
        File("/proc/$pid/statm").readText().split(' ')[1].toLong() * 4 / 1024
    }.getOrDefault(-1)

    /**
     * qemu-user: every guest service/app is a real HOST process whose cmdline contains the image path
     * ("/images/<id>/system/bin/..."), exactly how GuestVm.killZygoteChildren() finds them. Sum their
     * resident set to get the guest's TRUE footprint. The old code only summed processes that had
     * reported an adj — that left out zygote, system_server and SurfaceFlinger, i.e. precisely the fat
     * processes the host LMK kills, so the budget check almost never fired and zygote got SIGKILLed (137).
     */
    private fun guestTreeRssMb(): Long {
        if (marker.isEmpty()) return 0L
        var total = 0L
        File("/proc").listFiles()?.forEach { d ->
            val pid = d.name.toIntOrNull() ?: return@forEach
            val cmd = runCatching { File(d, "cmdline").readBytes() }.getOrDefault(byteArrayOf())
            if (String(cmd, Charsets.ISO_8859_1).contains(marker)) total += rssMb(pid).coerceAtLeast(0)
        }
        return total
    }

    private fun loop() {
        // SwiftDroid VM — fix for the recurring "zygote exit ... 137" (SIGKILL) boot loop on Android 4.x.
        //
        // The guest's "1 GB" is only a number shown to the guest (AEMU_RAM_KB / /proc/meminfo) plus a
        // Dalvik heap hint — it is NOT a hard cap like a JVM's -Xmx. Under qemu-user each guest process
        // is a host process; translation cache + several forked processes push the host RSS far past
        // 1 GB, and the host Android LMK SIGKILLs the fattest one (zygote). Retrying forks it again,
        // it grows, and it dies again. Reap cached apps proactively, well before the host runs dry.
        val minHost = if (lowRam) 2500L else MIN_HOST_MB
        // Budget-derived cache cap: ~1 cached app per 192 MB, small for small budgets (1 GB -> 5).
        val softCap = if (ramMb > 0) (ramMb / 192).coerceIn(3, MAX_CACHED) else if (lowRam) 4 else MAX_CACHED
        val hardCap = (softCap + 2).coerceAtMost(20)
        val budgetMb = if (ramMb > 0) ramMb.toLong() else Long.MAX_VALUE
        while (running) {
            Thread.sleep(2000)
            adj.keys.removeAll { !File("/proc/$it").exists() }
            val cached = adj.filter { it.value >= CACHED }.keys
            if (cached.isEmpty()) continue
            val avail = memAvailableMb()
            // Prefer the real whole-tree footprint; fall back to the adj-reporting subset if no
            // qemu-user processes were found (native arm64 engine does not expose the marker).
            val treeRss = guestTreeRssMb()
            val guestRss = if (treeRss > 0) treeRss else adj.keys.sumOf { rssMb(it).coerceAtLeast(0) }
            val hostTight = avail < minHost
            // Start reaping at ~85% of budget instead of 150%: by 150% the host LMK has already
            // killed zygote. Small budgets need that early headroom.
            val trigger = budgetMb * 85 / 100
            val needReap = cached.size > hardCap || (ramMb > 0 && guestRss > trigger) || hostTight
            if (!needReap) continue
            val sizes = cached.associateWith { rssMb(it) }
            var remaining = cached.size
            var rss = guestRss
            // Kill the least important, then the biggest, until back under the soft target or host recovered.
            val ordered = cached.sortedWith(compareBy<Int> { adj[it] ?: 0 }.thenByDescending { sizes[it] ?: 0 })
            for (victim in ordered) {
                if (!running) break
                if (!hostTight && remaining <= softCap && (!needReap || rss <= trigger)) break
                if (hostTight && avail >= minHost) break
                val a = adj[victim]
                runCatching { Os.kill(victim, OsConstants.SIGKILL) }
                adj.remove(victim)
                kills++
                remaining--
                rss -= (sizes[victim] ?: 0)
                log("memory: reaped background process $victim (adj $a, ${sizes[victim]} MB; cached $remaining, guest tree ~${rss} MB / ${budgetMb} MB, host free $avail MB)")
                Thread.sleep(250)
            }
            Thread.sleep(1500)
        }
    }

    companion object {
        /** HIDDEN_APP_MIN_ADJ (≤4.3) = CACHED_APP_MIN_ADJ (4.4+) = 9 */
        const val CACHED = 9
        const val MAX_CACHED = 10
        const val MIN_HOST_MB = 1500L
    }
}
