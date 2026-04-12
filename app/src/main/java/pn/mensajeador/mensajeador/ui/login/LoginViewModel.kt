package pn.mensajeador.mensajeador.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import pn.mensajeador.mensajeador.data.Result

import pn.mensajeador.mensajeador.R
import pn.mensajeador.mensajeador.data.LoginDataSource

class LoginViewModel(private val dataSource: LoginDataSource) : ViewModel() {

    private val _loginForm = MutableLiveData<LoginFormState>()
    val loginFormState: LiveData<LoginFormState> = _loginForm

    fun login(username: String, password: String, totp: String, accountServer: String) {
        // can be launched in a separate asynchronous job
        val result = dataSource.login(username, password, totp, accountServer)

        if (result is Result.SuccessReauth || result is Result.SuccessLogin) {
            // Check if account is new to the device
            // If new, prompt user to indicate whether to make this account default
            // Send to chat screen
        } else {
            // Render an error to the user — login failed
        }
    }

    fun loginDataChanged(username: String, password: String, totp: String) {
        if (!isUserNameValid(username)) {
            _loginForm.value = LoginFormState(usernameError = R.string.invalid_username)
        } else if (!isPasswordValid(password)) {
            _loginForm.value = LoginFormState(passwordError = R.string.invalid_password)
        } else if (!isTOTPValid(totp)) {
            _loginForm.value = LoginFormState(totpError = 1)
        } else {
            _loginForm.value = LoginFormState(isDataValid = true)
        }
    }

    // A placeholder username validation check
    private fun isUserNameValid(username: String): Boolean {
        return username.isNotBlank()
    }

    // A placeholder password validation check
    private fun isPasswordValid(password: String): Boolean {
        return password.isNotBlank()
    }

    private fun isTOTPValid(totp: String): Boolean {
        return totp.length == 6
    }
}