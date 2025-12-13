package com.iosdevlog.netassist.manager

import kotlinx.coroutines.runBlocking
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue
import java.io.File

/**
 * Property-based tests for FileLogger
 */
class FileLoggerPropertyTest {
    
    /**
     * Feature: network-assistant, Property 23: Received data is written to file when enabled
     * Validates: Requirements 7.5
     * 
     * For any received data when "save received to file" is enabled, 
     * the data should be appended to the specified file
     */
    @Test
    fun testReceivedDataIsWrittenToFile() = runBlocking {
        // Run 100 iterations
        repeat(100) {
            // Create a temporary file for testing
            val tempFile = File.createTempFile("netassist_test_", ".log")
            tempFile.deleteOnExit()
            
            try {
                val fileLogger = FileLogger(tempFile.absolutePath)
                
                // Generate random test data
                val testData = "Test data ${Random.nextInt()}"
                
                // Write data to file
                fileLogger.write(testData)
                fileLogger.close()
                
                // Read the file and verify the data was written
                val fileContent = tempFile.readText()
                
                assertTrue(
                    fileContent.contains(testData),
                    "File should contain the written data: $testData"
                )
            } finally {
                // Clean up
                tempFile.delete()
            }
        }
    }
    
    /**
     * Test that multiple writes append to the file
     */
    @Test
    fun testMultipleWritesAppendToFile() = runBlocking {
        val tempFile = File.createTempFile("netassist_test_", ".log")
        tempFile.deleteOnExit()
        
        try {
            val fileLogger = FileLogger(tempFile.absolutePath)
            
            val testDataList = mutableListOf<String>()
            
            // Write multiple entries
            repeat(10) {
                val testData = "Entry $it: ${Random.nextInt()}"
                testDataList.add(testData)
                fileLogger.write(testData)
            }
            
            fileLogger.close()
            
            // Read the file and verify all data was written
            val fileContent = tempFile.readText()
            
            for (testData in testDataList) {
                assertTrue(
                    fileContent.contains(testData),
                    "File should contain all written data: $testData"
                )
            }
        } finally {
            tempFile.delete()
        }
    }
}
