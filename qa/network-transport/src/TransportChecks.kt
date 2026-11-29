package localqa

import android.app.Activity
import android.app.Application
import android.app.Instrumentation
import android.content.Context
import android.content.ContextWrapper
import android.os.Bundle
import java.io.IOException
import java.net.Proxy
import java.net.SocketTimeoutException
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.TrustManagerFactory
import javax.net.ssl.X509TrustManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.linuxdo.android.data.SessionStore
import org.linuxdo.android.net.DohConfigProvider
import org.linuxdo.android.net.DohFailoverCoordinator
import org.linuxdo.android.net.DohFailoverInterceptor
import org.linuxdo.android.net.NetworkRouteMode
import org.linuxdo.android.net.NetworkStateMonitor
import org.linuxdo.android.net.buildSharedHttpClient

/** Uses production clients with local fixtures; never starts the app or contacts the forum. */
class TransportChecks : Instrumentation() {
    private var group = "replay"

    override fun callApplicationOnCreate(app: Application) = Unit

    override fun onCreate(args: Bundle?) {
        super.onCreate(args)
        group = args?.getString("group") ?: "replay"
        start()
    }

    override fun onStart() {
        val results = Bundle()
        try {
            when (group) {
                "replay" -> checkFailureReplay(results)
                "system" -> checkSystemWrites(results)
                else -> error("Unknown group: $group")
            }
        } catch (error: Throwable) {
            results.putString("fatal", error.stackTraceToString().take(1600))
        }
        finish(Activity.RESULT_OK, results)
    }

    private val isolatedContext get() = object : ContextWrapper(targetContext) {
        override fun getApplicationContext(): Context = this
        override fun getSharedPreferences(name: String, mode: Int) =
            baseContext.getSharedPreferences("qa_transport_$name", mode)
    }

    private fun checkFailureReplay(results: Bundle) {
        val provider = object : DohConfigProvider {
            override fun isDohEnabled() = true
            override fun isDohAutoFailoverEnabled() = true
            override fun isDohAutoOptimizeEnabled() = false
            override fun getDohServerUrl(): String? = null
            override fun getDohServersJson(): String? = null
            override fun getDohCustomServersJson(): String? = null
        }
        // Observe the original Call only; disable asynchronous recovery/probes.
        val stoppedScope = CoroutineScope(SupervisorJob().apply { cancel() })
        val monitor = NetworkStateMonitor(isolatedContext)
        for (mode in listOf("tls", "timeout", "post", "cancel", "stale", "http429", "success")) {
            val calls = AtomicInteger()
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            val failure: IOException = if (mode == "timeout") SocketTimeoutException("fixture")
                else SSLHandshakeException("DoH: ech_config_missing")
            val coordinator = DohFailoverCoordinator(
                isolatedContext, provider, "fixture", monitor, scope = stoppedScope,
                clientFactory = { _, _, owner, _ ->
                    OkHttpClient.Builder()
                        .addInterceptor(DohFailoverInterceptor(owner))
                        .addInterceptor { chain ->
                            val attempt = calls.incrementAndGet()
                            if (mode == "cancel" && attempt == 1) {
                                entered.countDown()
                                check(release.await(4, TimeUnit.SECONDS))
                            }
                            when (mode) {
                                "success", "http429" -> response(chain.request(), if (mode == "success") 200 else 429)
                                else -> throw failure
                            }
                        }.build()
                },
            )
            val originalClient = coordinator.currentClient
            if (mode == "stale") {
                val replacement = OkHttpClient.Builder().addInterceptor { chain ->
                    calls.incrementAndGet()
                    response(chain.request(), 200)
                }.build()
                coordinator.currentEpoch.set(coordinator.currentEpoch.get().copy(generation = 2, client = replacement))
            }
            val request = Request.Builder().url("https://fixture.invalid/")
                .apply { if (mode == "post") post("data".toRequestBody()) }.build()
            val call = originalClient.newCall(request)
            val outcomeMatches = if (mode == "cancel") {
                val done = CountDownLatch(1)
                var failed = false
                call.enqueue(object : Callback {
                    override fun onFailure(call: Call, error: IOException) { failed = true; done.countDown() }
                    override fun onResponse(call: Call, response: Response) { response.close(); done.countDown() }
                })
                check(entered.await(3, TimeUnit.SECONDS))
                call.cancel()
                release.countDown()
                check(done.await(4, TimeUnit.SECONDS))
                failed && call.isCanceled()
            } else {
                val result = runCatching { call.execute().use { it.code } }
                when (mode) {
                    "success" -> result.getOrNull() == 200
                    "http429" -> result.getOrNull() == 429
                    else -> result.exceptionOrNull() === failure
                }
            }
            val verdict = if (calls.get() == 1 && outcomeMatches) "PASS" else "FAIL"
            results.putString(mode, "$verdict calls=${calls.get()} outcome=$outcomeMatches")
            originalClient.dispatcher.executorService.shutdown()
            originalClient.connectionPool.evictAll()
            coordinator.currentEpoch.get().transport?.close()
        }
    }

    private fun response(request: Request, code: Int) = Response.Builder()
        .request(request).code(code).message("fixture").protocol(Protocol.HTTP_1_1)
        .body("{}".toResponseBody()).build()

    private fun checkSystemWrites(results: Bundle) {
        val certificate = context.assets.open("localhost.pem").use {
            CertificateFactory.getInstance("X.509").generateCertificate(it)
        }
        val keyStore = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null)
            setCertificateEntry("test", certificate)
        }
        val trustFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(keyStore) }
        val trustManager = trustFactory.trustManagers.filterIsInstance<X509TrustManager>().single()
        val ssl = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trustManager), null) }
        for (method in listOf("POST", "PUT", "DELETE")) {
            val calls = AtomicInteger()
            val client = buildSharedHttpClient(SessionStore(isolatedContext), "fixture", routeMode = NetworkRouteMode.SYSTEM)
                .newBuilder().sslSocketFactory(ssl.socketFactory, trustManager).proxy(Proxy.NO_PROXY)
                .callTimeout(8, TimeUnit.SECONDS)
                .addNetworkInterceptor { chain -> calls.incrementAndGet(); chain.proceed(chain.request()) }
                .build()
            try {
                val request = Request.Builder().url("https://localhost:18763/")
                    .method(method, "data".toRequestBody()).build()
                val status = client.newCall(request).execute().use { it.code }
                val verdict = if (calls.get() == 1 && status == 503) "PASS" else "FAIL"
                results.putString(method, "$verdict calls=${calls.get()} status=$status")
            } finally {
                client.dispatcher.executorService.shutdown()
                client.connectionPool.evictAll()
            }
        }
    }
}
