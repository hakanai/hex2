package garden.ephemeral.hex.binary.util

/**
 * Interface for classes which are just wrappers around a single value, for some purpose.
 *
 * Generally, such classes will also be inline value classes.
 *
 * @param T the type of this class.
 * @param I the type of the wrapper.
 */
interface Wrapper<T : Wrapper<T, I>, I> {
    /**
     * Unwraps to get at the contained value.
     *
     * @return the wrapped value.
     */
    fun unwrap(): I

    /**
     *
     * @param T the type of wrapper the [wrap] method will create.
     * @param I the type of the contained object.
     */
    interface Companion<T : Wrapper<T, I>, I> {
        /**
         * Wraps the given value.
         *
         * @receiver the value to wrap.
         * @return the wrapper.
         */
        fun I.wrap(): T
    }
}