package model

/**
 * A constructor for the many to many relationship between projects and employees.
 *
 * Project assignments involve a project object and an employee object, representing an assignment to work on a project.
 *
 * @property projectId Unique ID representing a project. Automatically generated rather than manually assigned.
 * @property employeeId Unique ID representing an employee. Automatically generated rather than manually assigned.
 */
data class ProjectAssignment(
    var projectId: Int,
    var employeeId: Int,
)
