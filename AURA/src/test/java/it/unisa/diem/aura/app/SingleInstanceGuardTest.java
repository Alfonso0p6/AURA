/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.aura.app;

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
public class SingleInstanceGuardTest {
    
    public SingleInstanceGuardTest() {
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
     * Test of verificaEAcquisisci method, of class SingleInstanceGuard.
     */
    @Test
    public void testVerificaEAcquisisci() {
        System.out.println("verificaEAcquisisci");
        SingleInstanceGuard instance = null;
        instance.verificaEAcquisisci();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }

    /**
     * Test of rilascia method, of class SingleInstanceGuard.
     */
    @Test
    public void testRilascia() {
        System.out.println("rilascia");
        SingleInstanceGuard instance = null;
        instance.rilascia();
        // TODO review the generated test code and remove the default call to fail.
        fail("The test case is a prototype.");
    }
    
}
