package com.deventra.data.remote.retrofit

import com.deventra.data.remote.RemoteRejectedException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException

/**
 * Menguji permintaan HTTP yang dirakit Retrofit untuk Supabase tanpa jaringan: interceptor terakhir
 * berperan sebagai server, mencatat permintaan dan mengembalikan jawaban yang disiapkan.
 */
class RetrofitRemoteStoreTest {

    private class FakeServer : Interceptor {
        val requests = mutableListOf<Request>()
        val bodies = mutableListOf<String>()
        val replies = ArrayDeque<Pair<Int, String>>()

        fun reply(code: Int, body: String = "") = replies.addLast(code to body)

        override fun intercept(chain: Interceptor.Chain): Response {
            val request = chain.request()
            requests += request
            bodies += request.body?.let { body -> Buffer().also { body.writeTo(it) }.readUtf8() }.orEmpty()
            val (code, body) = replies.removeFirstOrNull() ?: (200 to "[]")
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("status $code")
                .body(body.toResponseBody("application/json".toMediaType()))
                .build()
        }
    }

    private val server = FakeServer()
    private var token: String? = "jwt-sesi"

    private val store = RetrofitRemoteStore.create(
        supabaseUrl = "https://contoh.supabase.co/",
        anonKey = "kunci-anon",
        accessToken = { token },
        // Server tiruan = interceptor terakhir; header Supabase dipasang create() di depannya.
        client = OkHttpClient.Builder().addInterceptor(server).build()
    )

    private fun row(id: String) = JsonObject(mapOf("id" to JsonPrimitive(id), "title" to JsonPrimitive("Acara $id")))

    @Test
    fun fetchAll_mengirimGetDenganUrutanHeaderDanMembacaBaris() = runBlocking {
        server.reply(200, """[{"id":"e1","title":"Seminar"},{"id":"e2","title":"Workshop"}]""")

        val rows = store.fetchAll("events")

        assertEquals(listOf("e1", "e2"), rows.map { it["id"]!!.jsonPrimitive.content })
        val request = server.requests.single()
        assertEquals("GET", request.method)
        assertEquals("/rest/v1/events", request.url.encodedPath)
        assertEquals("*", request.url.queryParameter("select"))
        assertEquals("seq.desc", request.url.queryParameter("order"))
        assertEquals("1000", request.url.queryParameter("limit"))
        assertEquals("0", request.url.queryParameter("offset"))
        assertEquals("kunci-anon", request.header("apikey"))
        assertEquals("Bearer jwt-sesi", request.header("Authorization"))
    }

    @Test
    fun fetchAll_mengambilHalamanBerikutnyaBilaHalamanPenuh() = runBlocking {
        val fullPage = (1..RetrofitRemoteStore.PAGE_SIZE).joinToString(",", "[", "]") { """{"id":"t$it"}""" }
        server.reply(200, fullPage)
        server.reply(200, """[{"id":"terakhir"}]""")

        val rows = store.fetchAll("tickets")

        assertEquals(RetrofitRemoteStore.PAGE_SIZE.toInt() + 1, rows.size)
        assertEquals(listOf("0", "1000"), server.requests.map { it.url.queryParameter("offset") })
    }

    @Test
    fun tanpaSesi_authorizationMemakaiKunciAnon() = runBlocking {
        token = null
        assertTrue(store.isReachable())
        val request = server.requests.single()
        assertEquals("/rest/v1/event_categories", request.url.encodedPath)
        assertEquals("1", request.url.queryParameter("limit"))
        assertEquals("Bearer kunci-anon", request.header("Authorization"))
    }

    @Test
    fun upsert_mengirimPostOnConflictDanBodyJsonArray() = runBlocking {
        server.reply(201)

        store.upsert("tickets", listOf(row("a"), row("b")), keyColumn = "id")

        val request = server.requests.single()
        assertEquals("POST", request.method)
        assertEquals("id", request.url.queryParameter("on_conflict"))
        assertEquals("id,title", request.url.queryParameter("columns"))
        assertTrue(request.header("Prefer")!!.contains("resolution=merge-duplicates"))
        val sent = Json.parseToJsonElement(server.bodies.single()).jsonArray
        assertEquals(listOf("a", "b"), sent.map { it.jsonObject["id"]!!.jsonPrimitive.content })
    }

    @Test
    fun daftarKosong_tidakMengirimPermintaan() = runBlocking {
        store.upsert("tickets", emptyList(), "id")
        store.update("tickets", "id", emptyList(), JsonObject(emptyMap()))
        store.delete("tickets", "id", emptyList())
        assertTrue(server.requests.isEmpty())
    }

    @Test
    fun update_mengirimPatchDenganFilterInDanHanyaKolomBerubah() = runBlocking {
        server.reply(204)

        store.update("tickets", "id", listOf("t1", "t,2"), JsonObject(mapOf("status" to JsonPrimitive("DIBATALKAN"))))

        val request = server.requests.single()
        assertEquals("PATCH", request.method)
        assertEquals("in.(\"t1\",\"t,2\")", request.url.queryParameter("id"))
        assertEquals("""{"status":"DIBATALKAN"}""", server.bodies.single())
    }

    @Test
    fun deleteDanRpc_memakaiMethodDanPathYangBenar() = runBlocking {
        server.reply(204)
        server.reply(204)

        store.delete("notifications", "id", listOf("n1"))
        store.resetDemoData()

        assertEquals("DELETE", server.requests[0].method)
        assertEquals("in.(\"n1\")", server.requests[0].url.queryParameter("id"))
        assertEquals("POST", server.requests[1].method)
        assertEquals("/rest/v1/rpc/reset_demo_data", server.requests[1].url.encodedPath)
    }

    @Test
    fun http400_menjadiPenolakanPermanen() = runBlocking {
        server.reply(400, """{"message":"column \"x\" does not exist"}""")
        try {
            store.upsert("events", listOf(row("e")), "id")
            fail("Seharusnya melempar RemoteRejectedException")
        } catch (rejected: RemoteRejectedException) {
            assertTrue(rejected.message!!.contains("400"))
        }
    }

    @Test
    fun http503Dan401_dianggapGangguanSementara() = runBlocking {
        for (code in listOf(503, 401)) {
            server.reply(code, "gangguan")
            try {
                store.fetchAll("events")
                fail("Seharusnya melempar IOException untuk HTTP $code")
            } catch (rejected: RemoteRejectedException) {
                fail("HTTP $code tidak boleh dianggap penolakan permanen")
            } catch (transient: IOException) {
                assertTrue(transient.message!!.contains("$code"))
            }
        }
    }

    @Test
    fun inFilter_mengutipNilaiDanMeloloskanTandaKutip() {
        assertEquals("in.(\"a\",\"b\\\"c\")", RetrofitRemoteStore.inFilter(listOf("a", "b\"c")))
    }
}
