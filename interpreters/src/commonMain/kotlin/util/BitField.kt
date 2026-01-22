package garden.ephemeral.hex.interpreters.util

interface BitField<B : UnsignedInt<B>> {
    /**
     * The number of bits you have to shift this field to the right
     * to move its lowest bit to the lowest bit of the full value
     */
    val shift: Int

    /**
     * The number of bits the field takes up.
     */
    val numBits: Int

    /**
     * A mask matching the field, after it has been shifted to the lowest bit.
     */
    val mask: B

    /**
     * A mask matching the field in-place.
     */
    val maskInPlace: B

    /**
     * Evaluates the bit field against a packed unsigned value,
     * shifting and masking the value to pull out this single field.
     *
     * @param value the packed value.
     * @return the value of this bit field for that value.
     */
    fun evaluate(value: B): B

    /**
     * Packs a value back into the position it should occupy for this field.
     *
     * @param value the value.
     * @return the packed value.
     * @throws IllegalArgumentException if the value is out of bounds.
     */
    fun pack(value: B): B

    /**
     * Creates a bit field which contains the next `numBits` above the bits
     * contained by this one.
     *
     * @param numBits the number of bits.
     * @return the bit field.
     */
    fun next(numBits: Int): BitField<B>
}
