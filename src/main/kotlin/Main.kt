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
import utils.readNextBoolean
import java.io.File

class Main {}

val employeeService = EmployeeService(XMLSerializer(File("employees.xml")))
val projectService = ProjectService(XMLSerializer(File("projects.xml")))
val assignmentService = ProjectAssignmentService(XMLSerializer(File("assignments.xml")))

fun main() {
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
        > | 4) Toggle Leave                 |
        > | 5) Add Project                  |
        > | 6) Remove Project               |
        > | 7) List Projects                |
        > | 8) Toggle Activity              |
        > | 9) Mark Project Complete        |
        > | 10) Add Employee to Project     |
        > | 11) List All Project Assignments|
        > | 12) Calculate Completion Time   |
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
        4 -> toggleLeave()
        5 -> addProject()
        6 -> deleteProject()
        7 -> listProjects()
        8 -> toggleActive()
        9 -> completeProject()
        10 -> addProjectAssignment()
        11 -> getProjectAssignments()
        12 -> calculateCompletionTime()
        98 -> save()
        99 -> load()
        }
    } while (input != 0)
}

fun addEmployee() {
    print("Employee Id:")
    val id = readNextInt()
    print("First Name:")
    val firstName = readNextString()
    print("Last Name:")
    val lastName = readNextString()
    print("Email:")
    val email = readNextString()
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

fun listEmployees() {
    println(employeeService.getEmployees().toString())
}

fun toggleLeave () {
    print("Employee Id to toggle:")
    val employeeId = readNextInt()
    employeeService.toggleLeave(employeeId)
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
    println(projectService.getProjects().toString())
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
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        employeeService.load()
        projectService.load()
        assignmentService.load()
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}