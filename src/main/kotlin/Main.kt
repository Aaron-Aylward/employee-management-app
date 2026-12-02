import io.github.oshai.kotlinlogging.KotlinLogging
import model.Employee
import model.Project
import service.ProjectService
import service.EmployeeService
import service.ProjectAssignmentService
import utils.readNextString
import utils.readNextInt
import utils.readNextDouble
import persistence.XMLSerializer
import java.io.File

class Main {}

val employeeService = EmployeeService(XMLSerializer(File("employees.xml")))
val projectService = ProjectService(XMLSerializer(File("projects.xml")))
val assignmentService = ProjectAssignmentService(XMLSerializer(File("assignments.xml")))
private val logger = KotlinLogging.logger {}


fun main() {
    logger.info { "Starting" }
    runMenu()
}

fun mainMenu():Int {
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
        """.trimMargin(">")
    )
    return readNextInt("==> ")
}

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
        0 -> logger.info {"Closing App"}
        98 -> save()
        99 -> load()
        }
    } while (input != 0)
}

fun addEmployee() {
    var validEmail: Boolean = false

    print("Employee Id:")
    val id = readNextInt()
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

    employeeService.addEmployee(Employee(id, firstName, lastName, email, specialization, salary, onLeave, hours))
    print("Employee Added")
}

fun deleteEmployee() {
    print("Employee Id to delete:")
    val employeeId = readNextInt()

    if (employeeService.deleteEmployee(employeeId)) {
        print("Employee Deleted")
    } else {
        print("Employee not found")
    }
}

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

fun listEmployees() {
    println(employeeService.getEmployees().toString())
}

fun toggleLeave () {
    print("Employee Id to toggle:")
    val employeeId = readNextInt()
    employeeService.toggleLeave(employeeId)
}

fun calculatePay() {
    print("Employee Id to calculate:")
    val employeeId = readNextInt()
    print(employeeService.calculatePay(employeeId))
}

fun addProject() {
    print("Project Id:")
    val id: Int = readNextInt()
    print("Project Name:")
    val name: String = readNextString()
    print("Project Description:")
    val description: String = readNextString()
    val active = true
    val completed = false
    print("Estimated completion time (in months):")
    val estCompleteTime: Double = readNextDouble()

    projectService.addProject(Project(id, name, description, active, completed, estCompleteTime))
    print("Project Added")
}

fun deleteProject() {
    print("Project Id to delete:")
    val projectId = readNextInt()

    if (projectService.deleteProject(projectId)) {
        print("Project Deleted")
    } else {
        print("Project not found")
    }
}

fun listProjects() {
    print("""
        1. List all Employees
        2. List by specialization
    """.trimIndent())
    val input = readNextInt()
    if (input == 1)  {
        println(projectService.getProjects().toString())
    }
    if (input == 2) {
        print("Enter text to search:")
        val search = readNextString()
        employeeService.getEmployeesBySpecialization(search)
    }
}

fun toggleActive() {
    print("Project to activate/deactivate:")
    val projectId = readNextInt()
    projectService.toggleActive(projectId)
}

fun completeProject() {
    print("Project Id to complete:")
    val projectId = readNextInt()
    projectService.completeProject(projectId)
}

fun addProjectAssignment() {
    print("Project Id to add assignment:")
    val projectId = readNextInt()
    print("Employee Id to assign:")
    val employeeId = readNextInt()

    assignmentService.assignProject(employeeId, projectId)
    print("Employee Assigned to Project successfully")
}

fun getProjectAssignments() {
    print("Project Id to get assignments from:")
    val projectId = readNextInt()
    println(assignmentService.getProjectAssignment(projectId).toString())
}

fun removeFromProject() {
    print("Project to remove an employee from:")
    val projectId = readNextInt()

    print("Employee Id to remove from project:")
    val employeeId = readNextInt()
    assignmentService.removeFromProject(employeeId, projectId)
}

fun calculateCompletionTime() {
    print("Project ID to calculate:")
    val projectId = readNextInt()

    val projectTime: Double = projectService.getCompletionTime(projectId)
    val assignmentTime: Double = assignmentService.calculateCompletionTime(projectId) ?: 0.0

    if (assignmentTime > 0.0) {
        val result: Double = projectTime / assignmentTime
        println("Estimated completion time: $result months")
    } else {
        println("No employees assigned to this project.")
    }
}

fun save() {
    try {
        employeeService.store()
        projectService.store()
        assignmentService.store()
        logger.info {"Saved Data"}
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        employeeService.load()
        projectService.load()
        assignmentService.load()
        logger.info {"Loaded Data"}
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}