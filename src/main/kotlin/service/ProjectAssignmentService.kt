package service

import persistence.Serializer
import model.ProjectAssignment

class ProjectAssignmentService (serializerType: Serializer) {
    private var serializer: Serializer = serializerType
    private var projectAssignment = ArrayList<ProjectAssignment>()

    fun assignProject( employeeId: Int, projectId: Int): Boolean {
        if(projectAssignment.any { it.employeeId == employeeId && it.projectId == projectId }) {
            return false
        }
        projectAssignment.add(ProjectAssignment(employeeId, projectId))
        return true
    }

    fun getProjectAssignment(projectId: Int): List<Int> {
        val projectAssignmentList = ArrayList<Int>()

        for (projectAssignment in projectAssignment) {
            if (projectAssignment.projectId == projectId) {
                projectAssignmentList.add(projectAssignment.employeeId)
            }
        }
        return projectAssignmentList
    }

    fun removeFromProject(employeeId: Int, projectId: Int): Boolean {
        val projectAssignmentList = ArrayList<ProjectAssignment>()
        for (projectAssignment in projectAssignment) {
            if (projectAssignment.projectId == projectId && projectAssignment.employeeId == employeeId) {
                projectAssignmentList.removeAt(projectAssignment.employeeId)
                println("Employee Removed Succesfully")
                return true
            }
        }
        println("Project or employee was not found")
        return false
    }

    fun calculateCompletionTime (id: Int): Double? {
        var count = 0

        for (projectAssignment in projectAssignment) {
            if (projectAssignment.projectId == id) {
                count ++
            }
        }
        return if (count == 0) {
            null
        } else {
            count.toDouble()
        }
    }

    fun load() {
        val array = serializer.read(Array<ProjectAssignment>::class.java)
        projectAssignment = array.toCollection(ArrayList())
    }

    // @Throws(Exception::class)
    fun store() {
        serializer.write(projectAssignment)
    }
}