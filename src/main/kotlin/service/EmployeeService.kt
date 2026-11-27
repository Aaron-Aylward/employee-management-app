package service

import model.Employee

class EmployeeService {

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

    fun calculatePay(employee: Employee): String {
        val pay = (employee.hoursWorked.toDouble() * employee.salary)
        return pay.toString().format("%.2f", pay)
    }

    fun toggleLeave(employee: Employee) {
        if (employee.onLeave == true) {
            employee.onLeave = false
            println("${employee.firstName} ${employee.lastName} is now on leave")
        } else {
            employee.onLeave = true
            println("${employee.firstName} ${employee.lastName} has returned from leave")
        }
    }

    fun updateEmployee(employee: Employee, salary: Double, hoursWorked: Int, specialization: String) {
        employee.specialization = specialization
        employee.hoursWorked = hoursWorked
        employee.salary = salary
    }
}

