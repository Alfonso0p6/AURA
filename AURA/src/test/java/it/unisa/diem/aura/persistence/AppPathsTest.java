/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.persistence;

import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author marig
 */
@Disabled("Test ancora da implementare")
public class AppPathsTest {
    
    public AppPathsTest() {
    }
    
    @BeforeAll
    public static void setUpClass() {
    }
    
    @AfterAll
    public static void tearDownClass() {
    }
    
    @BeforeEach
    public void setUp() {
    }
    
    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of getAppDataDirectory method, of class AppPaths.
     */
    @Test
    public void testGetAppDataDirectory() {
        System.out.println("getAppDataDirectory");
        Path expResult = null;
        Path result = AppPaths.getAppDataDirectory();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getArchivioDirectory method, of class AppPaths.
     */
    @Test
    public void testGetArchivioDirectory() {
        System.out.println("getArchivioDirectory");
        Path expResult = null;
        Path result = AppPaths.getArchivioDirectory();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of getLockFilePath method, of class AppPaths.
     */
    @Test
    public void testGetLockFilePath() {
        System.out.println("getLockFilePath");
        Path expResult = null;
        Path result = AppPaths.getLockFilePath();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
