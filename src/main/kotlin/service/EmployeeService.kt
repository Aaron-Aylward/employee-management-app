package service

import persistence.Serializer
import model.Employee

class EmployeeService (serializerType: Serializer, ) {
    private var serializer: Serializer = serializerType


    private var employees = ArrayList<Employee>()

    private var lastId: Int = 0

    private fun getId(): Int = lastId++

    fun addEmployee(employee: Employee) {
        employee.id = getId()
        employees.add(employee)
    }

    fun getEmployees(): List<Employee> {
        return employees
    }

    fun employeesToString(): String {
        return employees.toString()
    }

    fun deleteEmployee(id: Int): Boolean = employees.removeIf { it.id == id }

    fun getEmployeesBySpecialization(specialization: String) = employees.filter { it.specialization.contains(specialization, ignoreCase = true) }

    fun calculatePay(id: Int): String {
        for (employee in employees) {
            if (employee.id == id) {
                val pay = (employee.hoursWorked.toDouble() * employee.salary)
                return pay.toString().format("%.2f", pay)}
        }
        return "Employee Not Found"
    }

    fun toggleLeave(id: Int): Boolean {
        for (employee in employees) {
            if (employee.id == id && employee.onLeave) {
                employee.onLeave = false
                print("Employee Returned From Leave")
                return true
            } else if (employee.id == id) {
                employee.onLeave = true
                print("Employee Now On Leave")
                return true
            }
        }
        return false
    }

    fun updateEmployee(id: Int, salary: Double, hoursWorked: Int, specialization: String) {
        for (employee in employees) {
            if (employee.id == id) {
                employee.specialization = specialization
                employee.hoursWorked = hoursWorked
                employee.salary = salary
            }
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
