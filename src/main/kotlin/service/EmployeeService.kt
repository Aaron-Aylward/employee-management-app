package service

import model.Employee
import persistence.Serializer

class EmployeeService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType

    private var employees = ArrayList<Employee>()

    private var lastId: Int = 0

    private fun getId(): Int = lastId++

    fun addEmployee(employee: Employee) {
        employee.id = getId()
        employees.add(employee)
    }

    fun getEmployees(): List<Employee> = employees

    fun employeesToString(): String = employees.toString()

    fun deleteEmployee(id: Int): Boolean = employees.removeIf { it.id == id }

    fun getEmployeesBySpecialization(specialization: String) =
        employees.filter {
            it.specialization.contains(specialization, ignoreCase = true)
        }

    fun calculatePay(id: Int): String =
        employees.find { it.id == id }?.let {
            "%.2f".format(it.hoursWorked * it.salary)
        } ?: "Employee Not Found"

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

    fun load() {
        val array = serializer.read(Array<Employee>::class.java)
        employees = array.toCollection(ArrayList())

        lastId = (employees.maxOfOrNull { it.id } ?: -1) + 1
    }

    // @Throws(Exception::class)
    fun store() {
        serializer.write(employees)
    }
}
