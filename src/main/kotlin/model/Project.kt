package model

/**
 * Constructor for a project.
 *
 * A project has a unique ID, as well as a name and descrption, and active and complete status, and an estimated completion time.
 *
 * @property projectId Unique ID representing a project. Automatically generated rather than manually assigned.
 * @property name The name of the project.
 * @property description A description of the project.
 * @property active A boolean representing if the project is being actively worked on.
 * @property complete A boolean representing if the project is complete or not. Intended for archival purposes.
 * @property estCompleteTime Estimated completion time in months.
 */
data class Project(
    var projectId: Int,
    var name: String,
    var description: String,
    var active: Boolean,
    var complete: Boolean,
    var estCompleteTime: Double,
) {
    /**
     * Returns a string of the project, including all project properties.
     *
     * @return A formatted string containing the project's details.
     */
    override fun toString(): String =
        "Project(projectId=$projectId, name='$name', description='$description', active=$active, complete=$complete, estCompleteTime=$estCompleteTime)\n"
}
