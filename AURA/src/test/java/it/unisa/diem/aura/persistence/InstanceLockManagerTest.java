package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exception.PersistenzaException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InstanceLockManagerTest {
    
    private static Path classTempDir;

    private Path testRunDir;
    private Path lockFilePath;
    private InstanceLockManager instance1;
    private InstanceLockManager instance2;
    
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
