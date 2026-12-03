package utils

/**
 * Reads an integer from the console.
 *
 * Repeatedly prompts the user until a valid integer is entered.
 *
 * @param prompt The message displayed before requesting input. Defaults to an empty string.
 * @return The integer entered by the user.
 */
fun readNextInt(prompt: String = ""): Int {
    while (true) {
        print(prompt)

        val value = readln().trim().toIntOrNull()
        if (value != null) {
            return value
        }
        println("Please enter a valid integer")
    }
}

/**
 * Reads a string from the console.
 *
 * @param prompt The message displayed before requesting input. Defaults to an empty string.
 * @return The string entered by the user.
 */
fun readNextString(prompt: String = ""): String {
    print(prompt)
    return readln()
}

/**
 * Reads a double from the console.
 *
 * Repeatedly prompts the user until a valid double is entered.
 *
 * @param prompt The message displayed before requesting input. Defaults to an empty string.
 * @return The double entered by the user.
 */
fun readNextDouble(prompt: String = ""): Double {
    while (true) {
        print(prompt)

        val value = readln().trim().toDoubleOrNull()
        if (value != null) {
            return value
        }
        println("Please enter a valid double")
    }
}

/**
 * Reads a boolean from the console. Unused in program, implemented in case it is needed in
 * future versions
 *
 * Accepts "y", "yes", and "true" as true. Any other input is treated as false.
 *
 * @param prompt The message displayed before requesting input. Defaults to an empty string.
 * @return True if the user enters an accepted true value, otherwise false.
 */
fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readNextString().lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}
