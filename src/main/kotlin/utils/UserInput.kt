package utils

fun readNextInt(prompt: String = ""): Int {
    while (true){
    print(prompt)

    val value = readln().trim().toIntOrNull()
    if (value != null) {
        return value
    }
    println("Please enter a valid integer")
}
}

fun readNextString(prompt: String = ""): String {
    print(prompt)
    return readln()
}

fun readNextBoolean(prompt: String = ""): Boolean {
    print(prompt)
    return when (readNextString().lowercase()) {
        "y", "yes", "true" -> true
        else -> false
    }
}