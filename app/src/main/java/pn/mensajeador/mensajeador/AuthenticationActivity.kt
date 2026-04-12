package pn.mensajeador.mensajeador

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.enableEdgeToEdge
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import com.fasterxml.jackson.databind.JsonNode
import pn.mensajeador.mensajeador.ui.login.LoginActivity
import pn.mensajeador.mensajeador.util.FileUtil

class AuthenticationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val biometricPrompt = BiometricPrompt(this@AuthenticationActivity, mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                Toast.makeText(applicationContext, "Authentication error: $errString ($errorCode)", Toast.LENGTH_SHORT).show()
            }

            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                afterAuthenticated()
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                Toast.makeText(applicationContext, "Authentication failed", Toast.LENGTH_SHORT).show()
            }
        })
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(getString(R.string.biometric_prompt_title))
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .setConfirmationRequired(false)
            .setNegativeButtonText("Cancel")
            .build()

        val enrollLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {}
        setContentView(R.layout.activity_authentication)
        val buttonClick = findViewById<Button>(R.id.prompt_biometric_authentication)
        buttonClick.setOnClickListener {
            val biometricManager = BiometricManager.from(this)
            @Suppress("SwitchIntDef")
            when (biometricManager.canAuthenticate(BIOMETRIC_STRONG)) {
                BiometricManager.BIOMETRIC_SUCCESS ->
                    biometricPrompt.authenticate(promptInfo)

                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE ->
                    afterAuthenticated()

                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE ->
                    afterAuthenticated()

                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                    val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                        putExtra(Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED, BIOMETRIC_STRONG)
                    }
                    enrollLauncher.launch(enrollIntent)
                }
            }
        }
    }

    fun afterAuthenticated() {
        // Read accounts.json file
        val accountNode = FileUtil().readJsonNode(this, "accounts.json", true) ?:
            FileUtil().mapper.createObjectNode().set("accounts", FileUtil().mapper.createArrayNode())

        val accountNodeAccounts = accountNode.get("accounts")
        val accountNodeDefault = accountNode.get("default")
        val aNodeDefVal = if (accountNodeDefault.isInt) accountNodeDefault.asInt() else null

        // Identify if the user has yet to log into any accounts
        if (accountNodeAccounts.size() == 0) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            return
        }

        if (aNodeDefVal == null || aNodeDefVal > accountNodeAccounts.size()) {
            // Launch the account selection activity
            return
        }

        // User has default
        // Launch chat activity, passing accountNodeAccounts
    }
}