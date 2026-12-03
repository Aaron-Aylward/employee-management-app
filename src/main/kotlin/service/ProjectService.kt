
package service

import calculateCompletionTime
import model.Project
import persistence.Serializer

/**
 * Service for managing projects.
 *
 * Provides functionality for adding, retrieving, updating, and deleting projects,
 * as well as managing project statuses and storing project data.
 *
 * @property serializer The serializer used to load and store project data.
 * @property projects The list of projects currently managed by the service.
 * @property lastId The next unique ID to be assigned to a project.
 */
class ProjectService(
    serializerType: Serializer,
) {
    private var serializer: Serializer = serializerType
    private var projects = ArrayList<Project>()
    private var lastId: Int = 0

    /**
     * Generates a unique ID for a new project.
     *
     * @return The next available project ID.
     */
    private fun getId(): Int = lastId++

    /**
     * Adds a project to the service.
     *
     * Automatically assigns the project a unique ID and sets its active status
     * to true before adding it to the project list.
     *
     * @param project The project to be added.
     */
    fun addProject(project: Project) {
        project.projectId = getId()
        project.active = true
        projects.add(project)
    }

    /**
     * Retrieves all projects currently managed by the service.
     *
     * @return A list containing all projects.
     */
    fun getProjects(): List<Project> = projects

    /**
     * Converts the project list into a string.
     *
     * @return A string representation of all projects.
     */
    fun projectsToString(): String = projects.toString()

    /**
     * Retrieves the estimated completion time of a project.
     *
     * @param id The unique ID of the project.
     * @return The estimated completion time, or -1.0 if the project is not found.
     */
    fun getCompletionTime(id: Int): Double {
        val project = projects.find { it.projectId == id }
        return project?.estCompleteTime ?: -1.0
    }

    /**
     * Deletes a project using its unique ID.
     *
     * @param id The unique ID of the project to be deleted.
     * @return True if a project was deleted, otherwise false.
     */
    fun deleteProject(id: Int): Boolean = projects.removeIf { it.projectId == id }

    /**
     * Toggles a project's active status.
     *
     * Changes the project's active status and prints a message indicating
     * whether the project is now active or inactive.
     *
     * @param id The unique ID of the project.
     * @return True if the project was found and its status changed, otherwise false.
     */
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

    /**
     * Marks a project as complete.
     *
     * Only projects that have not already been completed can be marked as complete.
     *
     * @param id The unique ID of the project.
     * @return True if the project was found and marked as complete, otherwise false.
     */
    fun completeProject(id: Int): Boolean =
        projects.find { it.projectId == id && !it.complete }?.let {
            it.complete = true
            print("Project is now complete")
            true
        } ?: false

    /**
     * Loads project data from storage.
     *
     * Deserializes the stored project data and updates the project list.
     * Also updates the next available ID based on the highest existing project ID.
     */
    fun load() {
        val array = serializer.read(Array<Project>::class.java)
        projects = array.toCollection(ArrayList())

        lastId = (projects.maxOfOrNull { it.projectId } ?: -1) + 1
    }

    /**
     * Stores the current project list.
     *
     * Serializes the project list using the configured serializer.
     */
    fun store() {
        serializer.write(projects)
    }
}
