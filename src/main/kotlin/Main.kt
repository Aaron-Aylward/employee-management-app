
import io.github.oshai.kotlinlogging.KotlinLogging
import model.Employee
import model.Project
import persistence.XMLSerializer
import service.EmployeeService
import service.ProjectAssignmentService
import service.ProjectService
import utils.readNextDouble
import utils.readNextInt
import utils.readNextString
import java.io.File

/**
 * Main class for the Employee Management App.
 *
 * Initialises the employee, project, and project assignment services
 * using XML serializers to manage persistent data.
 */
class Main

val employeeService = EmployeeService(XMLSerializer(File("employees.xml")))
val projectService = ProjectService(XMLSerializer(File("projects.xml")))
val assignmentService = ProjectAssignmentService(XMLSerializer(File("assignments.xml")))
private val logger = KotlinLogging.logger {}

/**
 * Starts the application.
 *
 * Logs the application startup and launches the main menu.
 */
fun main() {
    logger.info { "Starting" }
    runMenu()
}

/**
 * Displays the main menu and retrieves the user's selection.
 *
 * Provides access to employee management, project management,
 * project assignments, and data persistence operations.
 *
 * @return The menu option selected by the user.
 */
fun mainMenu(): Int {
    println(
        """
         
        > ----------------------------------
        > | Employee Management App         |
        > ----------------------------------
        > | Menu                            |
        > | 1) Add Employee                 |
        > | 2) Remove Employee              |
        > | 3) List Employees               |
        > | 4) Update Employee              |
        > | 5) Toggle Leave                 |
        > | 6) Calculate Pay                |
        > | 7) Add Project                  |
        > | 8) Remove Project               |
        > | 9) List Projects                |
        > | 10) Toggle Activity             |
        > | 11) Mark Project Complete       |
        > | 12) Add Employee to Project     |
        > | 13) List All Project Assignments|
        > | 14) Remove Employee From Project|
        > | 15) Calculate Completion Time   |
        > -----------------------------------
        > | 98) Save                        |
        > | 99) Load                        |
        > -----------------------------------
        > | 0) Exit                         |
        > -----------------------------------
        """.trimMargin(">"),
    )
    return readNextInt("==> ")
}

/**
 * Runs the main application menu.
 *
 * Repeatedly displays the menu and runs the corresponding function
 * based on the user's selection. Continues running until the user chooses
 * to exit the program.
 */
fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addEmployee()
            2 -> deleteEmployee()
            3 -> listEmployees()
            4 -> updateEmployee()
            5 -> toggleLeave()
            6 -> calculatePay()
            7 -> addProject()
            8 -> deleteProject()
            9 -> listProjects()
            10 -> toggleActive()
            11 -> completeProject()
            12 -> addProjectAssignment()
            13 -> getProjectAssignments()
            14 -> removeFromProject()
            15 -> calculateCompletionTime()
            0 -> logger.info { "Closing App" }
            98 -> save()
            99 -> load()
        }
    } while (input != 0)
}

/**
 * Adds a new employee to the application.
 *
 * Collects the employee's personal details, validates their email address,
 * and retrieves their specialisation, salary, and working hours before
 * adding them to the employee service. ID is generated automatically.
 */
fun addEmployee() {
    var validEmail = false

    print("First Name:")
    val firstName = readNextString()

    print("Last Name:")
    val lastName = readNextString()

    print("Email:")
    var email = readNextString()

    while (!validEmail) {
        if (email.contains("@") && email.contains(".")) {
            validEmail = true
        } else {
            println("Invalid email. Please try again.")
            print("Email:")
            email = readNextString()
        }
    }

    print("Specialisation:")
    val specialization = readNextString()

    print("Salary:")
    val salary = readNextDouble()

    print("Hours:")
    val hours = readNextInt()

    val onLeave = false

    employeeService.addEmployee(Employee(0, firstName, lastName, email, specialization, salary, onLeave, hours))
    println("Employee Added")
}

/**
 * Deletes an employee using their unique ID.
 *
 * Displays a message indicating whether the employee was successfully deleted.
 */
fun deleteEmployee() {
    print("Employee Id to delete:")
    val employeeId = readNextInt()

    if (employeeService.deleteEmployee(employeeId)) {
        print("Employee Deleted")
    } else {
        print("Employee not found")
    }
}

/**
 * Updates an existing employee's details.
 *
 * Collects the employee's ID, updated specialisation, salary, and working hours
 * before passing the changes to the employee service.
 */
fun updateEmployee() {
    print("Employee Id to edit:")
    val employeeId = readNextInt()
    print("Enter updated specialization:")
    val specialization = readNextString()
    print("Enter updated salary:")
    val salary = readNextDouble()
    print("Enter updated hours:")
    val hours = readNextInt()
    employeeService.updateEmployee(employeeId, salary, hours, specialization)
    print("Employee Updated")
}

/**
 *Displays employees or allows the user to search employees by specialisation.
 *
 * Provides the option to display all employees or search for employees
 * using a case-insensitive specialisation search.
 */
fun listEmployees() {
    println(
        """
        1. List all Employees
        2. List by specialization
        """.trimIndent(),
    )
    val input = readNextInt()
    if (input == 1) {
        println(employeeService.employeesToString())
    }
    if (input == 2) {
        print("Enter text to search:")
        val search = readNextString()
        println(employeeService.getEmployeesBySpecialization(search))
    }
}

/**
 * Toggles an employee's leave status.
 *
 * Retrieves the employee's ID and passes it to the employee service
 * to change their current leave status.
 */
fun toggleLeave() {
    print("Employee Id to toggle:")
    val employeeId = readNextInt()
    employeeService.toggleLeave(employeeId)
}

/**
 * Calculates and displays an employee's pay.
 *
 * Retrieves the employee's ID and displays their calculated pay
 * using the employee service.
 */
fun calculatePay() {
    print("Employee Id to calculate:")
    val employeeId = readNextInt()
    print(employeeService.calculatePay(employeeId))
}

/**
 * Adds a new project to the application.
 *
 * Collects the project name, description, and estimated completion time
 * before adding it to the project service. ID is generated automatically.
 */
fun addProject() {
    print("Project Name:")
    val name = readNextString()

    print("Project Description:")
    val description = readNextString()

    val active = true
    val completed = false

    print("Estimated completion time (in months):")
    val estCompleteTime = readNextDouble()

    projectService.addProject(
        Project(0, name, description, active, completed, estCompleteTime),
    )

    println("Project Added")
}

/**
 * Deletes a project using its unique ID.
 *
 * Displays a message indicating whether the project was successfully deleted.
 */
fun deleteProject() {
    print("Project Id to delete:")
    val projectId = readNextInt()

    if (projectService.deleteProject(projectId)) {
        print("Project Deleted")
    } else {
        print("Project not found")
    }
}

/**
 * Displays all projects
 */
fun listProjects() {
    println(projectService.projectsToString())
}

/**
 * Toggles a project's active status.
 *
 * Retrieves the project's ID and passes it to the project service
 * to change its current active status.
 */
fun toggleActive() {
    print("Project to activate/deactivate:")
    val projectId = readNextInt()
    projectService.toggleActive(projectId)
}

/**
 * Marks a project as complete.
 *
 * Retrieves the project's ID and passes it to the project service
 * to update its completion status.
 */
fun completeProject() {
    print("Project Id to complete:")
    val projectId = readNextInt()
    projectService.completeProject(projectId)
}

/**
 * Assigns an employee to a project.
 *
 * Retrieves the project and employee IDs before passing them
 * to the project assignment service.
 */
fun addProjectAssignment() {
    print("Project Id to add assignment:")
    val projectId = readNextInt()
    print("Employee Id to assign:")
    val employeeId = readNextInt()

    assignmentService.assignProject(employeeId, projectId)
    print("Employee Assigned to Project successfully")
}

/**
 * Displays all employees assigned to a specific project.
 *
 * @see ProjectAssignmentService.getProjectAssignment
 */
fun getProjectAssignments() {
    print("Project Id to get assignments from:")
    val projectId = readNextInt()
    println(assignmentService.getProjectAssignment(projectId).toString())
}

/**
 * Removes an employee from a project.
 *
 * Retrieves the project and employee IDs before passing them
 * to the project assignment service.
 */
fun removeFromProject() {
    print("Project to remove an employee from:")
    val projectId = readNextInt()

    print("Employee Id to remove from project:")
    val employeeId = readNextInt()
    assignmentService.removeFromProject(employeeId, projectId)
}

/**
 * Calculates the estimated completion time of a project.
 *
 * Divides the project's estimated completion time by the number of employees
 * assigned to it. Displays the result in months, provided at least one
 * employee is assigned to the project.
 */
fun calculateCompletionTime() {
    print("Project ID to calculate:")
    val projectId = readNextInt()

    val projectTime = projectService.getCompletionTime(projectId)
    val assignmentTime = assignmentService.calculateCompletionTime(projectId)

    if (assignmentTime > 0) {
        val result = projectTime / assignmentTime
        println("Estimated completion time: $result months")
    } else {
        println("No employees assigned to this project.")
    }
}

/**
 * Saves the current employee, project, and project assignment data.
 *
 * Uses the respective services to serialize the data into XML files.
 * Logs successful completion or displays an error if saving fails.
 */
fun save() {
    try {
        employeeService.store()
        projectService.store()
        assignmentService.store()
        logger.info { "Saved Data" }
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

/**
 * Loads employee, project, and project assignment data from storage.
 *
 * Uses the respective services to deserialize the data from XML files.
 * Logs successful completion or displays an error if loading fails.
 */
fun load() {
    try {
        employeeService.load()
        projectService.load()
        assignmentService.load()
        logger.info { "Loaded Data" }
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}
