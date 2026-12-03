
package service

import model.ProjectAssignment
import persistence.Serializer

/**
 * Service for managing project assignments.
 *
 * Provides functionality for assigning employees to projects, retrieving
 * project assignments, removing employees from projects, and storing assignment data.
 *
 * @property serializer The serializer used to load and store project assignment data.
 * @property projectAssignment The list of project assignments currently managed by the service.
 */
class ProjectAssignmentService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var projectAssignment = ArrayList<ProjectAssignment>()

    /**
     * Assigns an employee to a project.
     *
     * Checks whether the employee is already assigned to the project before
     * creating a new assignment.
     *
     * @param employeeId The unique ID of the employee to be assigned.
     * @param projectId The unique ID of the project.
     * @return True if the assignment was successful, otherwise false.
     */
    fun assignProject(
        employeeId: Int,
        projectId: Int,
    ): Boolean {
        if (projectAssignment.any {
                it.employeeId == employeeId && it.projectId == projectId
            }
        ) {
            return false
        }

        projectAssignment.add(ProjectAssignment(projectId, employeeId))
        return true
    }

    /**
     * Retrieves all employees assigned to a specific project.
     *
     * @param projectId The unique ID of the project.
     * @return A list of employee IDs assigned to the specified project.
     */
    fun getProjectAssignment(projectId: Int): List<Int> =
        projectAssignment
            .filter { it.projectId == projectId }
            .map { it.employeeId }

    /**
     * Removes an employee from a project.
     *
     * Prints a message indicating whether the removal was successful.
     *
     * @param employeeId The unique ID of the employee to be removed.
     * @param projectId The unique ID of the project.
     * @return True if the assignment was removed, otherwise false.
     */
    fun removeFromProject(
        employeeId: Int,
        projectId: Int,
    ): Boolean {
        val removed =
            projectAssignment.removeIf {
                it.employeeId == employeeId && it.projectId == projectId
            }

        println(if (removed) "Employee Removed Successfully" else "Project or employee was not found")

        return removed
    }

    /**
     * Calculates the number of employees assigned to a project for the purposes of
     * calculating completion time.
     *
     * @param id The unique ID of the project.
     * @return The number of employees assigned to the project.
     */
    fun calculateCompletionTime(id: Int): Int = projectAssignment.count { it.projectId == id }

    /**
     * Loads project assignment data from storage.
     *
     * Deserializes the stored assignment data and updates the project assignment list.
     */
    fun load() {
        val array = serializer.read(Array<ProjectAssignment>::class.java)
        projectAssignment = array.toCollection(ArrayList())
    }

    /**
     * Stores the current project assignment list.
     *
     * Serializes the project assignments using the configured serializer.
     */
    fun store() {
        serializer.write(projectAssignment)
    }
}
