package com.sesame.app.data

import com.sesame.app.data.ota.HttpRangeReader
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HttpRangeReaderTest {
    @Test
    fun `accepts complete range and rejects truncated response`() = runBlocking {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/full") { response ->
            response.responseHeaders.add("Content-Range", "bytes 0-3/4")
            response.sendResponseHeaders(206, 4)
            response.responseBody.use { it.write(byteArrayOf(1, 2, 3, 4)) }
        }
        server.createContext("/short") { response ->
            response.sendResponseHeaders(206, 0)
            response.responseBody.use { it.write(byteArrayOf(1, 2)) }
        }
        server.createContext("/error") { response ->
            response.sendResponseHeaders(404, 5)
            response.responseBody.use { it.write(ByteArray(5)) }
        }
        server.start()
        try {
            val base = "http://127.0.0.1:${server.address.port}"
            val reader = HttpRangeReader()
            assertArrayEquals(byteArrayOf(1, 2, 3, 4), reader.read("$base/full", 0, 4))
            assertNull(reader.read("$base/short", 0, 4))
            assertEquals(4L, reader.fileLength("$base/full"))
            assertNull(reader.fileLength("$base/error"))
        } finally {
            server.stop(0)
        }
    }
}
