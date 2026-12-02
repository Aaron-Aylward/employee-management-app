
package service

import model.ProjectAssignment
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class ProjectAssignmentServiceTest {
    private lateinit var emptyProjectAssignmentService: ProjectAssignmentService
    private lateinit var populatedProjectAssignmentService: ProjectAssignmentService

    private lateinit var assignment1: ProjectAssignment
    private lateinit var assignment2: ProjectAssignment
    private lateinit var assignment3: ProjectAssignment
    private lateinit var assignment4: ProjectAssignment

    @BeforeEach
    fun setUp() {
        assignment1 = ProjectAssignment(0, 1)
        assignment2 = ProjectAssignment(0, 2)
        assignment3 = ProjectAssignment(1, 1)
        assignment4 = ProjectAssignment(2, 3)

        emptyProjectAssignmentService =
            ProjectAssignmentService(XMLSerializer(File("test-project.xml")))

        populatedProjectAssignmentService =
            ProjectAssignmentService(XMLSerializer(File("test-project.xml")))

        populatedProjectAssignmentService.assignProject(1, 0)
        populatedProjectAssignmentService.assignProject(2, 0)
        populatedProjectAssignmentService.assignProject(1, 1)
        populatedProjectAssignmentService.assignProject(3, 2)
    }

    @Nested
    inner class AssignProject {
        @Test
        fun `Assign project returns true`() {
            assertTrue(emptyProjectAssignmentService.assignProject(1, 0))
        }

        @Test
        fun `Assign project adds assignment`() {
            emptyProjectAssignmentService.assignProject(1, 0)

            assertEquals(
                listOf(1),
                emptyProjectAssignmentService.getProjectAssignment(0),
            )
        }

        @Test
        fun `Assigning duplicate project returns false`() {
            assertFalse(populatedProjectAssignmentService.assignProject(1, 0))
        }

        @Test
        fun `Assigning same employee to different project returns true`() {
            assertTrue(populatedProjectAssignmentService.assignProject(1, 3))
        }

        @Test
        fun `Assigning different employee to same project returns true`() {
            assertTrue(populatedProjectAssignmentService.assignProject(4, 0))
        }
    }

    @Nested
    inner class GetProjectAssignment {
        @Test
        fun `Get project assignment returns employees assigned to project`() {
            assertEquals(
                listOf(1, 2),
                populatedProjectAssignmentService.getProjectAssignment(0),
            )
        }

        @Test
        fun `Get project assignment returns one employee when only one employee is assigned`() {
            assertEquals(
                listOf(1),
                populatedProjectAssignmentService.getProjectAssignment(1),
            )
        }

        @Test
        fun `Get project assignment returns empty list for nonexistent project`() {
            assertTrue(
                populatedProjectAssignmentService.getProjectAssignment(99).isEmpty(),
            )
        }

        @Test
        fun `Get project assignment returns empty list for empty service`() {
            assertTrue(
                emptyProjectAssignmentService.getProjectAssignment(0).isEmpty(),
            )
        }
    }

    @Nested
    inner class RemoveFromProject {
        @Test
        fun `Remove employee from project returns true`() {
            assertTrue(populatedProjectAssignmentService.removeFromProject(1, 0))
        }

        @Test
        fun `Remove employee from project removes assignment`() {
            populatedProjectAssignmentService.removeFromProject(1, 0)

            assertEquals(
                listOf(2),
                populatedProjectAssignmentService.getProjectAssignment(0),
            )
        }

        @Test
        fun `Remove employee from project returns false for nonexistent employee`() {
            assertFalse(populatedProjectAssignmentService.removeFromProject(99, 0))
        }

        @Test
        fun `Remove employee from project returns false for nonexistent project`() {
            assertFalse(populatedProjectAssignmentService.removeFromProject(1, 99))
        }

        @Test
        fun `Remove employee from empty service returns false`() {
            assertFalse(emptyProjectAssignmentService.removeFromProject(1, 0))
        }
    }

    @Nested
    inner class CalculateCompletionTime {
        @Test
        fun `Calculate completion time returns number of assigned employees`() {
            assertEquals(
                2,
                populatedProjectAssignmentService.calculateCompletionTime(0),
            )
        }

        @Test
        fun `Calculate completion time returns one for one assigned employee`() {
            assertEquals(
                1,
                populatedProjectAssignmentService.calculateCompletionTime(1),
            )
        }

        @Test
        fun `Calculate completion time returns zero for nonexistent project`() {
            assertEquals(
                0,
                populatedProjectAssignmentService.calculateCompletionTime(99),
            )
        }

        @Test
        fun `Calculate completion time returns zero for empty service`() {
            assertEquals(
                0,
                emptyProjectAssignmentService.calculateCompletionTime(0),
            )
        }
    }

    @Nested
    inner class Persistence {
        private val file = File("test-project.xml")

        @Test
        fun `Store saves project assignments`() {
            populatedProjectAssignmentService.store()

            val loadedService = ProjectAssignmentService(XMLSerializer(file))
            loadedService.load()

            assertEquals(
                listOf(1, 2),
                loadedService.getProjectAssignment(0),
            )
        }

        @Test
        fun `Store saves empty project assignments`() {
            emptyProjectAssignmentService.store()

            val loadedService = ProjectAssignmentService(XMLSerializer(file))
            loadedService.load()

            assertTrue(loadedService.getProjectAssignment(0).isEmpty())
        }

        @Test
        fun `Load restores project assignments`() {
            populatedProjectAssignmentService.store()

            val loadedService = ProjectAssignmentService(XMLSerializer(file))
            loadedService.load()

            assertEquals(
                listOf(1, 2),
                loadedService.getProjectAssignment(0),
            )

            assertEquals(
                listOf(1),
                loadedService.getProjectAssignment(1),
            )

            assertEquals(
                listOf(3),
                loadedService.getProjectAssignment(2),
            )
        }

        @Test
        fun `Load restores all assignments`() {
            populatedProjectAssignmentService.store()

            val loadedService = ProjectAssignmentService(XMLSerializer(file))
            loadedService.load()

            assertEquals(2, loadedService.calculateCompletionTime(0))
            assertEquals(1, loadedService.calculateCompletionTime(1))
            assertEquals(1, loadedService.calculateCompletionTime(2))
        }
    }
}
