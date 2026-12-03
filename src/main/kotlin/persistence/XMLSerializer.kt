
package persistence

import tools.jackson.dataformat.xml.XmlMapper
import tools.jackson.module.kotlin.kotlinModule
import java.io.File

/**
 * Serializer for writing and reading objects in XML format.
 *
 * Uses Jackson XmlMapper to convert objects to XML and deserialize
 * XML data back into objects. The XML data is stored in a specified file.
 *
 * @property file The file used to store and retrieve XML data.
 */
class XMLSerializer(
    private val file: File,
) : Serializer {
    private val mapper =
        XmlMapper
            .builder()
            .addModule(kotlinModule())
            .build()

    /**
     * Writes an object to the specified file in XML format.
     *
     * Uses pretty printing to make the generated XML easier to read.
     *
     * @param obj The object to be serialized.
     */
    override fun write(obj: Any?) {
        mapper.writerWithDefaultPrettyPrinter().writeValue(file, obj)
    }

    /**
     * Reads an object from the specified XML file and converts it
     * into the requested class type.
     *
     * @param classType The class type of the object to be deserialized.
     * @return The deserialized object of the specified type.
     */
    override fun <T> read(classType: Class<T>): T = mapper.readValue(file, classType)
}
