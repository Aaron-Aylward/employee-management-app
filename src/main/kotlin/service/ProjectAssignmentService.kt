package service

import model.ProjectAssignment
import persistence.Serializer

class ProjectAssignmentService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var projectAssignment = ArrayList<ProjectAssignment>()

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

    fun getProjectAssignment(projectId: Int): List<Int> =
        projectAssignment
            .filter { it.projectId == projectId }
            .map { it.employeeId }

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

    fun calculateCompletionTime(id: Int): Int = projectAssignment.count { it.projectId == id }

    fun load() {
        val array = serializer.read(Array<ProjectAssignment>::class.java)
        projectAssignment = array.toCollection(ArrayList())
    }

    // @Throws(Exception::class)
    fun store() {
        serializer.write(projectAssignment)
    }
}
