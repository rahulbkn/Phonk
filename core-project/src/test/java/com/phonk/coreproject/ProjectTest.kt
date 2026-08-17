package com.phonk.coreproject

import org.junit.Assert.*
import org.junit.Test

class ProjectTest {
    @Test
    fun `project creation has default values`() {
        val project = Project(id = "1", name = "Test")
        assertEquals("Test", project.name)
        assertEquals(0, project.layers.size)
    }
}
