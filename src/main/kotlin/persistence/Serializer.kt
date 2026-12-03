
package persistence

/**
 * Interface for serializing and deserializing objects.
 *
 * Provides methods for writing objects to storage and reading them back
 * as a specified class type.
 *
 * @see write
 * @see read
 */
interface Serializer {
    /**
     * Writes an object to storage.
     *
     * @param obj The object to be written.
     */
    fun write(obj: Any?)

    /**
     * Reads an object from storage and converts it to the specified class type.
     *
     * @param classType The class type of the object to be read.
     * @return The deserialized object of the specified type.
     */
    fun <T> read(classType: Class<T>): T
}
