package model

data class Employee(
    var id: Int,
    var firstName: String,
    var lastName: String,
    var email: String,
    var specialization: String,
    var salary: Double,
    var onLeave: Boolean,
    var hoursWorked: Int,
) {
    override fun toString(): String =
        "Employee(id=$id, firstName='$firstName', lastName='$lastName', email='$email', specialization='$specialization', salary=$salary, onLeave=$onLeave, hoursWorked=$hoursWorked)"
}
