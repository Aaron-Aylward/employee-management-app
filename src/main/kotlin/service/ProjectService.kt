package service

import model.Project


class ProjectService {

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

    fun toggleActiveProject(project: Project) {
        if (project.active == true) {
            project.active = false
            println("${project.name} is now marked not active")
        } else {
            project.active = true
            println("${project.name} is now marked active")
        }
    }

    fun completeProject(project: Project) {
        project.complete = true
        project.active = false
        println("${project.name} is now marked complete")
    }
}