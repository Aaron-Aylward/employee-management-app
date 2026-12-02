package service

import calculateCompletionTime
import model.Project
import persistence.Serializer


class ProjectService (serializerType: Serializer, ) {

    private var serializer: Serializer = serializerType
    private var projects =ArrayList<Project>()
    private var lastId: Int = 0

    private fun getId(): Int = lastId++

    fun addProject(project: Project) {
        project.projectId = getId()
        project.active = true
        projects.add(project)
    }

    fun getProjects(): List<Project> = projects

    fun projectsToString(): String {
        return projects.toString()
    }

    fun getCompletionTime(id: Int): Double {
        val project = projects.find { it.projectId == id }
        return project?.estCompleteTime ?: -1.0
    }

    fun deleteProject(id: Int): Boolean = projects.removeIf { it.projectId == id }

    fun toggleActive(id: Int): Boolean =
        projects.find { it.projectId == id }?.let {
            it.active = !it.active
            if (it.active) {
                print("Project is now active")
            } else {
                print("Project is now inactive")
            }
            true
        } ?: false


    fun completeProject(id: Int): Boolean =
        projects.find { it.projectId == id && !it.complete }?.let {
            it.complete = true
            print("Project is now complete")
            true
        } ?: false

    fun load() {
        val array = serializer.read(Array<Project>::class.java)
        projects = array.toCollection(ArrayList())

        lastId = (projects.maxOfOrNull { it.projectId } ?: -1) + 1
    }

    // @Throws(Exception::class)
    fun store() {
        serializer.write(projects)
    }
}