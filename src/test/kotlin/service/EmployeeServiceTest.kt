package service

import model.Employee
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class EmployeeServiceTest {
    private lateinit var emptyEmployeeService: EmployeeService
    private lateinit var populatedEmployeeService: EmployeeService
    private lateinit var employee1: Employee
    private lateinit var employee2: Employee
    private lateinit var employee3: Employee
    private lateinit var employee4: Employee
    private lateinit var employee5: Employee

    @BeforeEach
    fun setup() {
        employee1 =
            Employee(
                0,
                "John",
                "Smith",
                "john.smith@example.com",
                "Specialisation 1",
                45000.0,
                false,
                40,
            )

        employee2 =
            Employee(
                0,
                "Jane",
                "Doe",
                "jane.doe@example.com",
                "Specialisation 1",
                52000.0,
                false,
                38,
            )

        employee3 =
            Employee(
                0,
                "Michael",
                "Brown",
                "michael.brown@example.com",
                "Specialisation 2",
                60000.0,
                true,
                0,
            )

        employee4 =
            Employee(
                0,
                "Emily",
                "Wilson",
                "emily.wilson@example.com",
                "Specialisation 3",
                48000.0,
                false,
                35,
            )

        employee5 =
            Employee(
                0,
                "David",
                "Taylor",
                "david.taylor@example.com",
                "Specialisation 4",
                65000.0,
                false,
                40,
            )

        emptyEmployeeService = EmployeeService(XMLSerializer(File("test-employees.xml")))
        populatedEmployeeService = EmployeeService(XMLSerializer(File("test-employees.xml")))

        populatedEmployeeService.addEmployee(employee1)
        populatedEmployeeService.addEmployee(employee2)
        populatedEmployeeService.addEmployee(employee3)
        populatedEmployeeService.addEmployee(employee4)
    }

    @Nested
    inner class AddEmployee {
        @Test
        fun `Adding employee functions at baseline`() {
            emptyEmployeeService.addEmployee(employee1)

            assertEquals(1, emptyEmployeeService.getEmployees().size)
        }

        @Test
        fun `Adding multiple employees functions at baseline`() {
            emptyEmployeeService.addEmployee(employee1)
            emptyEmployeeService.addEmployee(employee2)
            emptyEmployeeService.addEmployee(employee3)

            assertEquals(3, emptyEmployeeService.getEmployees().size)
        }

        @Test
        fun `Employee id is automatically assigned`() {
            emptyEmployeeService.addEmployee(employee1)

            assertEquals(0, employee1.id)
        }

        @Test
        fun `Employee ids increment when adding employees`() {
            emptyEmployeeService.addEmployee(employee1)
            emptyEmployeeService.addEmployee(employee2)
            emptyEmployeeService.addEmployee(employee3)

            assertEquals(0, employee1.id)
            assertEquals(1, employee2.id)
            assertEquals(2, employee3.id)
        }

        @Test
        fun `Add employee does not remove existing employees`() {
            emptyEmployeeService.addEmployee(employee1)
            emptyEmployeeService.addEmployee(employee2)

            assertTrue(emptyEmployeeService.getEmployees().contains(employee1))
            assertTrue(emptyEmployeeService.getEmployees().contains(employee2))
            assertEquals(2, emptyEmployeeService.getEmployees().size)
        }
    }

    @Nested
    inner class EmployeesToString {
        @Test
        fun `Employees to string does not crash when used on empty service`() {
            val result = emptyEmployeeService.employeesToString()

            assertEquals("[]", result)
        }

        @Test
        fun `Employees to string functions with one employee`() {
            emptyEmployeeService.addEmployee(employee1)

            val result = emptyEmployeeService.employeesToString()

            assertTrue(result.contains("John"))
            assertTrue(result.contains("Smith"))
        }

        @Test
        fun `Employees to string functions with multiple employees`() {
            val result = populatedEmployeeService.employeesToString()

            assertTrue(result.contains("John"))
            assertTrue(result.contains("Jane"))
            assertTrue(result.contains("Michael"))
            assertTrue(result.contains("Emily"))
        }

        @Test
        fun `Employees to string contains particular information`() {
            val result = populatedEmployeeService.employeesToString()

            assertTrue(result.contains("Specialisation 1"))
            assertTrue(result.contains("Specialisation 2"))
            assertTrue(result.contains("Specialisation 3"))
        }

        @Test
        fun `Employees to string changes output after adding employee`() {
            val initialResult = emptyEmployeeService.employeesToString()

            emptyEmployeeService.addEmployee(employee1)

            val updatedResult = emptyEmployeeService.employeesToString()

            assertEquals("[]", initialResult)
            assertTrue(updatedResult.contains("John"))
            assertNotEquals(initialResult, updatedResult)
        }
    }

    @Nested
    inner class DeleteEmployee {
        @Test
        fun `Deleting an employee functions at baseline`() {
            val result = populatedEmployeeService.deleteEmployee(0)

            assertTrue(result)
            assertEquals(3, populatedEmployeeService.getEmployees().size)
        }

        @Test
        fun `Deleting a non existent employee does not crash`() {
            val result = emptyEmployeeService.deleteEmployee(0)

            assertFalse(result)
            assertEquals(0, emptyEmployeeService.getEmployees().size)
        }

        @Test
        fun `Correct employee is deleted when deleting`() {
            populatedEmployeeService.deleteEmployee(2)

            assertFalse(populatedEmployeeService.getEmployees().any { it.id == 2 })
            assertTrue(populatedEmployeeService.getEmployees().any { it.id == 1 })
        }

        @Test
        fun `Deleting multiple employees functions`() {
            val result1 = populatedEmployeeService.deleteEmployee(0)
            val result2 = populatedEmployeeService.deleteEmployee(1)

            assertTrue(result1)
            assertTrue(result2)
            assertEquals(2, populatedEmployeeService.getEmployees().size)
        }

        @Test
        fun `Deleting the same employee twice is not possible`() {
            val firstResult = populatedEmployeeService.deleteEmployee(0)
            val secondResult = populatedEmployeeService.deleteEmployee(0)

            assertTrue(firstResult)
            assertFalse(secondResult)
            assertEquals(3, populatedEmployeeService.getEmployees().size)
        }

        @Test
        fun `Deleting an employee does not affect other employees`() {
            populatedEmployeeService.deleteEmployee(0)

            val remainingEmployees = populatedEmployeeService.getEmployees()

            assertEquals(3, remainingEmployees.size)
            assertTrue(remainingEmployees.any { it.firstName == "Jane" })
            assertTrue(remainingEmployees.any { it.firstName == "Michael" })
            assertTrue(remainingEmployees.any { it.firstName == "Emily" })
        }
    }

    @Nested
    inner class GetEmployeesBySpecialization {
        @Test
        fun `Get employees by specialisation functions at baseline`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("Specialisation 1")

            assertEquals(2, result.size)
        }

        @Test
        fun `Get employees by specialisation returns correct employees`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("Specialisation 1")

            assertTrue(result.contains(employee1))
            assertTrue(result.contains(employee2))
        }

        @Test
        fun `Get employees by specialisation returns nothing when searched term does not exist`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("Specialisation 99")

            assertTrue(result.isEmpty())
        }

        @Test
        fun `Get employees by specialisation ignores case`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("specialisation 1")

            assertEquals(2, result.size)
        }

        @Test
        fun `Get employees by specialisation can find results when only part of a specialisation is entered`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("Specialisation")

            assertEquals(4, result.size)
        }

        @Test
        fun `Get employees by specialisation does not crash when used on empty service`() {
            val result =
                emptyEmployeeService
                    .getEmployeesBySpecialization("Specialisation 1")

            assertTrue(result.isEmpty())
        }

        @Test
        fun `Get employees by specialisation works on blank specialisations`() {
            val result =
                populatedEmployeeService
                    .getEmployeesBySpecialization("")

            assertEquals(4, result.size)
        }

        @Test
        fun `et employees by specialisation does not modify original list`() {
            populatedEmployeeService
                .getEmployeesBySpecialization("Specialisation 1")

            assertEquals(4, populatedEmployeeService.getEmployees().size)
        }
    }

    @Nested
    inner class CalculatePay {
        @Test
        fun `Calculate pay functions at baseline`() {
            val result = populatedEmployeeService.calculatePay(0)

            assertEquals("1800000.00", result)
        }

        @Test
        fun `Calculate pay for an employee with zero hours does not crash`() {
            val result = populatedEmployeeService.calculatePay(2)

            assertEquals("0.00", result)
        }

        @Test
        fun `Calculate pay does not crash when used on a nonexistent employee`() {
            val result = populatedEmployeeService.calculatePay(99)

            assertEquals("Employee Not Found", result)
        }

        @Test
        fun `Calculate pay does not crash when used on an empty service`() {
            val result = emptyEmployeeService.calculatePay(0)

            assertEquals("Employee Not Found", result)
        }

        @Test
        fun `Calculate pay rounds as intended`() {
            val result = populatedEmployeeService.calculatePay(0)

            assertTrue(result.matches(Regex("\\d+\\.\\d{2}")))
        }

        @Test
        fun `Calculate pay changes output after updating employee salary`() {
            populatedEmployeeService.updateEmployee(
                0,
                50000.0,
                40,
                "Specialisation 1",
            )

            val result = populatedEmployeeService.calculatePay(0)

            assertEquals("2000000.00", result)
        }
    }

    @Nested
    inner class ToggleLeave {
        @Test
        fun `Toggle leave functions when used on an employee not currently on leave`() {
            val result = populatedEmployeeService.toggleLeave(0)

            assertTrue(result)
            assertTrue(employee1.onLeave)
        }

        @Test
        fun `Toggle leave functions when used on an employee already on leave`() {
            val result = populatedEmployeeService.toggleLeave(2)

            assertTrue(result)
            assertFalse(employee3.onLeave)
        }

        @Test
        fun `Toggle leave doesn't crash when used on a nonexistent employee`() {
            val result = populatedEmployeeService.toggleLeave(99)

            assertFalse(result)
        }

        @Test
        fun `Toggle leave does not crash when used on an empty service`() {
            val result = emptyEmployeeService.toggleLeave(0)

            assertFalse(result)
        }

        @Test
        fun `Using toggle leave twice returns employee to original status`() {
            populatedEmployeeService.toggleLeave(0)
            populatedEmployeeService.toggleLeave(0)

            assertFalse(employee1.onLeave)
        }

        @Test
        fun `Toggle leave does not affect other employees`() {
            populatedEmployeeService.toggleLeave(0)

            assertTrue(employee1.onLeave)
            assertFalse(employee2.onLeave)
            assertTrue(employee3.onLeave)
            assertFalse(employee4.onLeave)
        }

        @Nested
        inner class UpdateEmployee {
            @Test
            fun `Update employee functions at baseline`() {
                populatedEmployeeService.updateEmployee(
                    0,
                    60000.0,
                    30,
                    "Specialisation 5",
                )

                assertEquals(60000.0, employee1.salary)
                assertEquals(30, employee1.hoursWorked)
                assertEquals("Specialisation 5", employee1.specialization)
            }

            @Test
            fun `Updating an employee does not change data that is not supposed to change`() {
                populatedEmployeeService.updateEmployee(
                    0,
                    55000.0,
                    35,
                    "Specialisation 5",
                )

                assertEquals("John", employee1.firstName)
            }

            @Test
            fun `Updating a nonexistent employee doesn't crash`() {
                populatedEmployeeService.updateEmployee(
                    99,
                    55000.0,
                    35,
                    "Specialisation 5",
                )

                assertEquals(45000.0, employee1.salary)
                assertEquals(4, populatedEmployeeService.getEmployees().size)
            }

            @Test
            fun `Updating an employee can't be used to generate a new one`() {
                emptyEmployeeService.updateEmployee(
                    0,
                    55000.0,
                    35,
                    "Specialisation 5",
                )

                assertTrue(emptyEmployeeService.getEmployees().isEmpty())
            }

            @Test
            fun `Updating an employee doesn't effect another`() {
                populatedEmployeeService.updateEmployee(
                    1,
                    70000.0,
                    25,
                    "Specialisation 5",
                )

                assertEquals(70000.0, employee2.salary)
                assertEquals(25, employee2.hoursWorked)
                assertEquals("Specialisation 5", employee2.specialization)

                assertEquals(45000.0, employee1.salary)
                assertEquals(40, employee1.hoursWorked)
                assertEquals("Specialisation 1", employee1.specialization)
            }
        }

        @Nested
        inner class Persistence {
            @Test
            fun `Store and load employees functions baseline`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                assertEquals(4, newEmployeeService.getEmployees().size)
            }

            @Test
            fun `Store and load employee details saves specific details`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                val loadedEmployee = newEmployeeService.getEmployees()[0]

                assertEquals("John", loadedEmployee.firstName)
                assertEquals("Smith", loadedEmployee.lastName)
                assertEquals("john.smith@example.com", loadedEmployee.email)
                assertEquals("Specialisation 1", loadedEmployee.specialization)
                assertEquals(45000.0, loadedEmployee.salary)
                assertFalse(loadedEmployee.onLeave)
                assertEquals(40, loadedEmployee.hoursWorked)
            }

            @Test
            fun `Store and load preserves and retrieves every employee`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                assertEquals(
                    populatedEmployeeService.getEmployees(),
                    newEmployeeService.getEmployees(),
                )
            }

            @Test
            fun `Store and load empty employee list doesn't crash`() {
                emptyEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                assertTrue(newEmployeeService.getEmployees().isEmpty())
            }

            @Test
            fun `Store and load preserves employee leave status`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                assertFalse(newEmployeeService.getEmployees()[0].onLeave)
                assertTrue(newEmployeeService.getEmployees()[2].onLeave)
            }

            @Test
            fun `Store and load preserves employee ids`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                assertEquals(0, newEmployeeService.getEmployees()[0].id)
                assertEquals(1, newEmployeeService.getEmployees()[1].id)
                assertEquals(2, newEmployeeService.getEmployees()[2].id)
                assertEquals(3, newEmployeeService.getEmployees()[3].id)
            }

            @Test
            fun `Store and load allows adding another employee`() {
                populatedEmployeeService.store()

                val newEmployeeService =
                    EmployeeService(
                        XMLSerializer(File("test-employees.xml")),
                    )

                newEmployeeService.load()

                val newEmployee =
                    Employee(
                        0,
                        "Test",
                        "Employee",
                        "test@example.com",
                        "Specialisation 5",
                        40000.0,
                        false,
                        40,
                    )

                newEmployeeService.addEmployee(newEmployee)

                assertEquals(5, newEmployeeService.getEmployees().size)
                assertEquals(4, newEmployee.id)
            }
        }
    }
}
