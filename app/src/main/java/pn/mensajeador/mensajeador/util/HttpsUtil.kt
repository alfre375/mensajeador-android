package pn.mensajeador.mensajeador.util

import android.util.Base64
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

class HttpsUtil {
    suspend fun sendRequestAsync(uri: String, method: String, headers: Map<String, String> = emptyMap(), body: String? = null) = withContext(
        Dispatchers.IO
    ) {
        sendHttpRequest(uri, method, headers)
    }

    val mapper = ObjectMapper()

    fun sendHttpRequest(
        uri: String,
        method: String = "GET",
        headers: Map<String, String> = emptyMap(),
        body: String? = null
    ): JsonNode {

        val url = URL(uri)
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = method.uppercase()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000

            // Set headers
            headers.forEach { (k, v) ->
                connection.setRequestProperty(k, v)
            }

            // Send body if applicable
            if (body != null && method.uppercase() in listOf("POST", "PUT", "DELETE")) {
                connection.doOutput = true
                connection.outputStream.use { os ->
                    os.write(body.toByteArray(Charsets.UTF_8))
                }
            }

            val statusCode = connection.responseCode

            // Choose correct stream
            val inputStream = if (statusCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }

            // Read raw bytes (IMPORTANT)
            val bytes = inputStream.readBytes()

            val root = mapper.createObjectNode()
            root.put("status", statusCode)

            // Add headers to response
            val headersNode = mapper.createObjectNode()
            connection.headerFields.forEach { (key, value) ->
                if (key != null && value != null) {
                    headersNode.put(key, value.joinToString(", "))
                }
            }
            root.set<JsonNode>("headers", headersNode)

            // Detect content type
            val contentType = connection.contentType ?: ""

            try {
                // Try parsing as JSON first
                val jsonNode = mapper.readTree(bytes)
                root.set<JsonNode>("body", jsonNode)

            } catch (e: Exception) {

                // Not JSON → decide text vs binary
                val isText = contentType.contains("text") ||
                        contentType.contains("json") ||
                        contentType.contains("xml")

                if (isText) {
                    val text = bytes.toString(Charsets.UTF_8)
                    root.put("body_raw", text)
                } else {
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    root.put("body_base64", base64)
                }
            }

            return root

        } finally {
            connection.disconnect()
        }
    }
}
