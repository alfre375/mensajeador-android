package pn.mensajeador.mensajeador.data

import com.fasterxml.jackson.databind.JsonNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pn.mensajeador.mensajeador.data.model.LoggedInUser
import pn.mensajeador.mensajeador.util.HttpsUtil
import java.io.IOException

/**
 * Class that handles authentication w/ login credentials and retrieves user information.
 */
class LoginDataSource {

    fun login(username: String, password: String, totp: String, accountServer: String): Result<LoggedInUser> {
        try {
            // TODO: handle loggedInUser authentication
            var mutAccountServer = accountServer
            val httpsUtil = HttpsUtil()
            // Verify valid server
            if (mutAccountServer.isBlank()) mutAccountServer = "xclamate.com"
            if (mutAccountServer.contains('/')) throw Exception("Server address cannot contain / (note: do not include https:// prefix)")
            if (!mutAccountServer.contains(':')) mutAccountServer += ":443"
            var resultIsServer: JsonNode
            CoroutineScope(Dispatchers.Main).launch {
                resultIsServer = httpsUtil.sendRequestAsync(
                    "https://"+mutAccountServer+"/usos_del_servidor/mensajeador",
                    "GET"
                )
                // 89!= is 0xF3D4
                if (resultIsServer.get("body_base64").toString() != "89Q=") throw Exception("Server did not claim to be a Mensajeador instance")

                // POST to /login and store new token
            }
            val fakeUser = LoggedInUser(java.util.UUID.randomUUID().toString(), "Jane Doe")
            return Result.SuccessLogin(fakeUser)
        } catch (e: Throwable) {
            return Result.Error(IOException("Error logging in", e))
        }
    }

    fun logout() {
        // TODO: revoke authentication
    }
}