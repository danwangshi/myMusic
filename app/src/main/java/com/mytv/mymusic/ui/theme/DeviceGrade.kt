package com.mytv.mymusic.ui.theme

import android.app.ActivityManager
import android.content.Context

/**
 * 设备性能分档。投影仪和电视盒子常不被系统认成电视（没有 leanback、uiMode 不是 TELEVISION），
 * 只靠 [isTelevision] 分档会漏掉它们，所以性能判断单独看内存和 CPU：
 * 低内存设备、CPU 核数不超过 2、总内存不足 2.5 GB 的按弱性能设备处理。
 * Application 启动时 resolve 一次，之后只读 [weak]。
 */
object DeviceGrade {
    @Volatile
    private var resolved = false

    @Volatile
    var weak: Boolean = false
        private set

    /** 解析一次分档并返回 [weak]；已解析过时直接返回结果。 */
    fun resolve(context: Context): Boolean {
        if (resolved) return weak
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val info = am?.let { ActivityManager.MemoryInfo().also(it::getMemoryInfo) }
        weak = am?.isLowRamDevice == true ||
            Runtime.getRuntime().availableProcessors() <= 2 ||
            (info != null && info.totalMem < 2_500_000_000L)
        resolved = true
        return weak
    }
}
