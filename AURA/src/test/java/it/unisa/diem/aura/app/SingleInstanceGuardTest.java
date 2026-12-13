package it.unisa.diem.aura.app;

import it.unisa.diem.aura.exceptions.PersistenzaException;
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


public class SingleInstanceGuardTest {
    
    private static Path classTempDir;

    private Path testRunDir;
    private Path lockFilePath;
    private SingleInstanceGuard guard1;
    private SingleInstanceGuard guard2;
    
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
