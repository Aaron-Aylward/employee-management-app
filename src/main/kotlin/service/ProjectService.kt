package service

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

    fun deleteProject(id: Int): Boolean = projects.removeIf { it.projectId == id }

    fun deleteNoLambda(id: Int): Boolean {
        for (projects in projects) {
            if (projects.projectId == id) {
                this.projects.remove(projects)
                return true
            }
        }
        return false
    }

    fun toggleActive(id: Int): Boolean {
        for (project in projects) {
            if (project.projectId == id && project.active == true) {
                project.active = false
                print("Project is now inactive")
                return true
            } else if (project.projectId == id && project.active == false) {
                project.active = true
                print("Project is now active")
                return true
            }
        }
        return false
    }


    fun completeProject(id: Int): Boolean {
        for (projects in projects) {
            if (projects.projectId == id && projects.complete == false) {
                projects.complete = true
                print("Project is now complete")
                return true
            }
        }
        return false
    }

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