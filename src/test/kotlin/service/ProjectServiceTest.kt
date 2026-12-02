package service

import model.Project
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class ProjectServiceTest {
    private lateinit var emptyProjectService: ProjectService
    private lateinit var populatedProjectService: ProjectService
    private lateinit var project1: Project
    private lateinit var project2: Project
    private lateinit var project3: Project
    private lateinit var project4: Project
    private lateinit var project5: Project

    @BeforeEach
    fun setUp() {
        project1 = Project(0, "Test1", "Sample1", true, false, 14.00)
        project2 = Project(1, "Test2", "Sample2", false, false, 14.00)
        project3 = Project(2, "Test3", "Sample3", true, false, 14.00)
        project4 = Project(3, "Test4", "Sample4", false, true, 14.00)
        project5 = Project(4, "Test5", "Sample5", true, false, 14.00)

        emptyProjectService = ProjectService(XMLSerializer(File("test-project.xml")))
        populatedProjectService = ProjectService(XMLSerializer(File("test-project.xml")))

        populatedProjectService.addProject(project1)
        populatedProjectService.addProject(project2)
        populatedProjectService.addProject(project3)
        populatedProjectService.addProject(project4)
    }

    @Nested
    inner class AddProject {
        @Test
        fun `Adding a project increases the project list size`() {
            val sizeBefore = emptyProjectService.getProjects().size

            emptyProjectService.addProject(project5)

            assertEquals(sizeBefore + 1, emptyProjectService.getProjects().size)
        }

        @Test
        fun `Adding a project assigns it a unique ID`() {
            emptyProjectService.addProject(project1)
            emptyProjectService.addProject(project2)

            assertEquals(0, project1.projectId)
            assertEquals(1, project2.projectId)
            assertNotEquals(project1.projectId, project2.projectId)
        }

        @Test
        fun `Adding a project automatically sets it to active`() {
            project5.active = false

            emptyProjectService.addProject(project5)

            assertTrue(project5.active)
        }

        @Test
        fun `Adding a project to populated service assigns next ID`() {
            populatedProjectService.addProject(project5)

            assertEquals(4, project5.projectId)
        }
    }

    @Nested
    inner class GetProjects {
        @Test
        fun `Getting projects from an empty service returns empty list`() {
            assertTrue(emptyProjectService.getProjects().isEmpty())
        }

        @Test
        fun `Getting projects returns all added projects`() {
            assertEquals(4, populatedProjectService.getProjects().size)
        }
    }

    @Nested
    inner class ProjectsToString {
        @Test
        fun `Empty service returns empty list as string`() {
            assertEquals("[]", emptyProjectService.projectsToString())
        }

        @Test
        fun `Populated service returns projects as string`() {
            assertEquals(
                populatedProjectService.getProjects().toString(),
                populatedProjectService.projectsToString(),
            )
        }
    }

    @Nested
    inner class GetCompletionTime {
        @Test
        fun `Getting completion time for existing project returns correct time`() {
            assertEquals(14.00, populatedProjectService.getCompletionTime(0))
        }

        @Test
        fun `Getting completion time for nonexistent project returns negative one`() {
            assertEquals(-1.0, populatedProjectService.getCompletionTime(99))
        }

        @Test
        fun `Getting completion time from empty service returns negative one`() {
            assertEquals(-1.0, emptyProjectService.getCompletionTime(0))
        }
    }

    @Nested
    inner class DeleteProject {
        @Test
        fun `Deleting existing project returns true`() {
            assertTrue(populatedProjectService.deleteProject(0))
        }

        @Test
        fun `Deleting existing project removes it from list`() {
            populatedProjectService.deleteProject(0)

            assertEquals(3, populatedProjectService.getProjects().size)
            assertFalse(populatedProjectService.getProjects().any { it.projectId == 0 })
        }

        @Test
        fun `Deleting nonexistent project returns false`() {
            assertFalse(populatedProjectService.deleteProject(99))
        }

        @Test
        fun `Deleting project from empty service returns false`() {
            assertFalse(emptyProjectService.deleteProject(0))
        }
    }

    @Nested
    inner class ToggleActive {
        @Test
        fun `Toggling active project makes it inactive`() {
            assertTrue(project1.active)

            assertTrue(populatedProjectService.toggleActive(0))

            assertFalse(project1.active)
        }

        @Test
        fun `Toggling inactive project makes it active`() {
            project2.active = false

            assertFalse(project2.active)

            assertTrue(populatedProjectService.toggleActive(1))

            assertTrue(project2.active)
        }

        @Test
        fun `Toggling project twice restores original state`() {
            val originalState = project1.active

            populatedProjectService.toggleActive(0)
            populatedProjectService.toggleActive(0)

            assertEquals(originalState, project1.active)
        }

        @Test
        fun `Toggling nonexistent project returns false`() {
            assertFalse(populatedProjectService.toggleActive(99))
        }

        @Test
        fun `Toggling project in empty service returns false`() {
            assertFalse(emptyProjectService.toggleActive(0))
        }
    }

    @Nested
    inner class CompleteProject {
        @Test
        fun `Completing incomplete project returns true`() {
            assertTrue(populatedProjectService.completeProject(0))
        }

        @Test
        fun `Completing incomplete project sets complete to true`() {
            populatedProjectService.completeProject(0)

            assertTrue(project1.complete)
        }

        @Test
        fun `Completing already completed project returns false`() {
            assertFalse(populatedProjectService.completeProject(3))
        }

        @Test
        fun `Completing nonexistent project returns false`() {
            assertFalse(populatedProjectService.completeProject(99))
        }

        @Test
        fun `Completing project in empty service returns false`() {
            assertFalse(emptyProjectService.completeProject(0))
        }
    }

    @Nested
    inner class Persistence {
        private val file = File("test-project.xml")

        @Test
        fun `Store writes projects to XML file`() {
            populatedProjectService.store()

            assertTrue(file.exists())
            assertTrue(file.length() > 0)
        }

        @Test
        fun `Store saves all projects`() {
            populatedProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            assertEquals(4, loadedService.getProjects().size)
        }

        @Test
        fun `Store saves empty project list`() {
            emptyProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            assertTrue(loadedService.getProjects().isEmpty())
        }

        @Test
        fun `Load restores saved projects`() {
            populatedProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            assertEquals(4, loadedService.getProjects().size)
        }

        @Test
        fun `Load restores project properties`() {
            populatedProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            val loadedProject = loadedService.getProjects()[0]

            assertEquals(project1.projectId, loadedProject.projectId)
            assertEquals(project1.name, loadedProject.name)
            assertEquals(project1.description, loadedProject.description)
            assertEquals(project1.active, loadedProject.active)
            assertEquals(project1.complete, loadedProject.complete)
            assertEquals(project1.estCompleteTime, loadedProject.estCompleteTime)
        }

        @Test
        fun `Load updates last ID correctly`() {
            populatedProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            val newProject =
                Project(
                    0,
                    "New Project",
                    "New Description",
                    false,
                    false,
                    10.00,
                )

            loadedService.addProject(newProject)

            assertEquals(4, newProject.projectId)
        }

        @Test
        fun `Load handles non sequential project IDs`() {
            populatedProjectService.deleteProject(1)
            populatedProjectService.store()

            val loadedService = ProjectService(XMLSerializer(file))
            loadedService.load()

            val newProject =
                Project(
                    0,
                    "New Project",
                    "New Description",
                    false,
                    false,
                    10.00,
                )

            loadedService.addProject(newProject)

            assertEquals(4, newProject.projectId)
        }
    }
}
