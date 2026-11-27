package model

data class Project(
    var projectId: Int,
    var name: String,
    var description: String,
    var active: Boolean,
    var complete: Boolean,
    var estCompleteTime: Double
)

{
    override fun toString(): String {
        return "Project(name='$name', description='$description', active=$active)"
    }
}