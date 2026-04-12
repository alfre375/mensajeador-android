package pn.mensajeador.mensajeador.data

/**
 * A generic class that holds a value with its loading status.
 * @param <T>
 */
sealed class Result<out T : Any> {

    data class SuccessLogin<out T : Any>(val data: T) : Result<T>()
    data class SuccessReauth<out T : Any>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()

    override fun toString(): String {
        return when (this) {
            is SuccessLogin<*> -> "SuccessLogin[data=$data]"
            is SuccessReauth<*> -> "SuccessReauth[data=$data]"
            is Error -> "Error[exception=$exception]"
        }
    }
}