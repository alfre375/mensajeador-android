package pn.mensajeador.mensajeador.util

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import java.io.File

class FileUtil {
    val mapper = ObjectMapper()

    fun saveJsonNode(
        context: Context,
        filename: String,
        jsonNode: JsonNode,
        encrypted: Boolean = false
    ) {
        val jsonString = mapper.writeValueAsString(jsonNode)

        if (encrypted) {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            val file = File(context.filesDir, filename)

            val encryptedFile = EncryptedFile.Builder(
                context,
                file,
                masterKey,
                EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
            ).build()

            encryptedFile.openFileOutput().use {
                it.write(jsonString.toByteArray())
            }

        } else {
            context.openFileOutput(filename, Context.MODE_PRIVATE).use {
                it.write(jsonString.toByteArray())
            }
        }
    }

    fun readJsonNode(
        context: Context,
        filename: String,
        encrypted: Boolean = false
    ): JsonNode? {
        return try {
            val jsonString = if (encrypted) {

                val masterKey = MasterKey.Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()

                val file = File(context.filesDir, filename)

                val encryptedFile = EncryptedFile.Builder(
                    context,
                    file,
                    masterKey,
                    EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
                ).build()

                encryptedFile.openFileInput().bufferedReader().use {
                    it.readText()
                }

            } else {
                context.openFileInput(filename)
                    .bufferedReader()
                    .use { it.readText() }
            }

            mapper.readTree(jsonString)

        } catch (e: Exception) {
            null
        }
    }
}