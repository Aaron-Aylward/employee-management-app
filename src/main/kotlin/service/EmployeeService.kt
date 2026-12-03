package service

import model.Employee
import persistence.Serializer

/**
 * Service for managing employees.
 *
 * Provides functionality for adding, retrieving, updating, and deleting employees,
 * as well as calculating pay, managing leave statuses, and storing employee data.
 *
 * @property serializer The serializer used to load and store employee data.
 * @property employees The list of employees currently managed by the service.
 * @property lastId Used to generate the next unique ID to be assigned to an employee.
 */
class EmployeeService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType

    private var employees = ArrayList<Employee>()

    private var lastId: Int = 0

    /**
     * Generates a unique ID for a new employee.
     *
     * @return The next available employee ID.
     */
    private fun getId(): Int = lastId++

    /**
     * Adds an employee to the service.
     *
     * Automatically assigns the employee a unique ID before adding them
     * to the employee list.
     *
     * @param employee The employee to be added.
     */
    fun addEmployee(employee: Employee) {
        employee.id = getId()
        employees.add(employee)
    }

    /**
     * Retrieves all employees currently managed by the service.
     *
     * @return A list containing all employees.
     */
    fun getEmployees(): List<Employee> = employees

    /**
     * Converts the employee list into a string.
     *
     * @return A string representation of all employees.
     */
    fun employeesToString(): String = employees.toString()

    /**
     * Deletes an employee using their unique ID.
     *
     * @param id The unique ID of the employee to be deleted.
     * @return True if an employee was deleted, otherwise false.
     */
    fun deleteEmployee(id: Int): Boolean = employees.removeIf { it.id == id }

    /**
     * Retrieves employees whose specialisation matches the provided text.
     *
     * Performs a case-insensitive search and allows partial matches.
     *
     * @param specialization The specialisation to search for.
     * @return A list of employees matching the provided specialisation.
     */
    fun getEmployeesBySpecialization(specialization: String) =
        employees.filter {
            it.specialization.contains(specialization, ignoreCase = true)
        }

    /**
     * Calculates an employee's pay based on their salary and hours worked.
     *
     * @param id The unique ID of the employee.
     * @return The calculated pay formatted to two decimal places,
     * or "Employee Not Found" if no matching employee exists.
     */
    fun calculatePay(id: Int): String =
        employees.find { it.id == id }?.let {
            "%.2f".format(it.hoursWorked * it.salary)
        } ?: "Employee Not Found"

    /**
     * Toggles an employee's leave status.
     *
     * Changes the employee's leave status and prints a message
     * indicating whether they have started or returned from leave.
     *
     * @param id The unique ID of the employee.
     * @return True if the employee was found and their leave status changed,
     * otherwise false.
     */
    fun toggleLeave(id: Int): Boolean =
        employees.find { it.id == id }?.let {
            it.onLeave = !it.onLeave

            if (it.onLeave) {
                print("Employee Now On Leave")
            } else {
                print("Employee Returned From Leave")
            }

            true
        } ?: false

    /**
     * Updates an employee's salary, hours worked, and specialisation.
     * Other information was deemed as unnecessary to update.
     *
     * @param id The unique ID of the employee to be updated.
     * @param salary The employee's new salary.
     * @param hoursWorked The employee's updated hours worked.
     * @param specialization The employee's new specialisation.
     */
    fun updateEmployee(
        id: Int,
        salary: Double,
        hoursWorked: Int,
        specialization: String,
    ) {
        employees.find { it.id == id }?.apply {
            this.specialization = specialization
            this.hoursWorked = hoursWorked
            this.salary = salary
        }
    }

    /**
     * Loads employee data from storage.
     *
     * Deserializes the stored employee data and updates the employee list.
     * Also updates the next available ID based on the highest existing employee ID.
     */
    fun load() {
        val array = serializer.read(Array<Employee>::class.java)
        employees = array.toCollection(ArrayList())

        lastId = (employees.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
     * Stores the current employee list.
     *
     * Serializes the employee list using the configured serializer.
     */
    fun store() {
        serializer.write(employees)
    }
}
