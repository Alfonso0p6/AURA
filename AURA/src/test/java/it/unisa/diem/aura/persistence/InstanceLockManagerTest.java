/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.persistence;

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
public class InstanceLockManagerTest {
    
    public InstanceLockManagerTest() {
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
     * Test of acquisisciLock method, of class InstanceLockManager.
     */
    @Test
    public void testAcquisisciLock() {
        System.out.println("acquisisciLock");
        InstanceLockManager instance = null;
        boolean expResult = false;
        boolean result = instance.acquisisciLock();
        assertEquals(expResult, result);
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rilasciaLock method, of class InstanceLockManager.
     */
    @Test
    public void testRilasciaLock() {
        System.out.println("rilasciaLock");
        InstanceLockManager instance = null;
        instance.rilasciaLock();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
