package model

/**
 * Constructor for an employee.
 *
 * An employee has a unique ID, as well as personal details, a specialisation,
 * salary information, leave status, and recorded working hours.
 *
 * @property id The unique identifier assigned to the employee. Automatically generated rather than manually assigned
 * @property firstName The employee's first name.
 * @property lastName The employee's last name.
 * @property email The employee's email address.
 * @property specialization The employee's area of specialisation. Somewhat synonymous with their job title.
 * @property salary The employee's salary.
 * @property onLeave Indicates whether the employee is currently on leave.
 * @property hoursWorked The total number of hours worked by the employee in a pay period.
 */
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
    /**
     * Returns a string of the employee, including all employee properties.
     *
     * @return A formatted string containing the employee's details.
     */
    override fun toString(): String =
        "Employee(id=$id, firstName='$firstName', lastName='$lastName', email='$email', specialization='$specialization', salary=$salary, onLeave=$onLeave, hoursWorked=$hoursWorked)\n"
}
