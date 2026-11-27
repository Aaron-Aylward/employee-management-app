import io.github.oshai.kotlinlogging.KotlinLogging
import model.Employee
import model.Project
import service.ProjectService
import service.EmployeeService
import utils.readNextString
import utils.readNextInt
import utils.readNextBoolean

class Main {}

fun main() {
    runMenu()
}

fun mainMenu():Int {
    print(
        """
        > ---------------------------
        > | Employee Management App |
        > ---------------------------
        > | Menu                    |
        > | 1) Add Employee         |
        > | 2) Remove Employee      |
        > | 3) List Employees       |
        > | 4) Toggle Leave         |
        > ---------------------------
        > | 0) Exit                 |
        """.trimMargin(">")
    )
    return readNextInt("==> ")
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {

        }
    } while (input != 0)
}

