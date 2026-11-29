package org.linuxdo.android.net

import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException

/**
 * 上报当前传输的连接故障，供后续请求使用恢复后的客户端。
 * 不创建脱离原 Call 取消/超时及仓库调度的新请求；是否重试由调用方决定。
 */
class DohFailoverInterceptor(
    private val coordinator: DohFailoverCoordinator,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val currentEpoch = coordinator.currentEpoch.get()
        try {
            return chain.proceed(chain.request())
        } catch (e: IOException) {
            // 旧客户端可能晚于新代次启动，不能把旧通道的失败计到新通道上。
            if (!chain.call().isCanceled() && currentEpoch.client.interceptors.any { it === this } &&
                coordinator.isFailoverEligible(e)) {
                coordinator.reportFailure(currentEpoch.generation, currentEpoch.server.id, e)
            }
            throw e
        }
    }
}
