package it.unisa.diem.aura.persistence;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AppPathsTest {
    
    private static String initialOsName;
    private static String initialUserHome;

    private String osName;
    private String userHome;
    private Path baseAppDataDir;

    public AppPathsTest() {
        this.osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        this.userHome = System.getProperty("user.home");
    }
    
    @BeforeAll
    public static void setUpClass() {
        initialOsName = System.getProperty("os.name");
        initialUserHome = System.getProperty("user.home");
        assertNotNull(initialUserHome, "La property user.home deve essere valorizzata");
    }
    
    @AfterAll
    public static void tearDownClass() {
        assertEquals(initialOsName, System.getProperty("os.name"));
        assertEquals(initialUserHome, System.getProperty("user.home"));
    }
    
    @BeforeEach
    public void setUp() {
        this.osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        this.userHome = System.getProperty("user.home");
        this.baseAppDataDir = AppPaths.getAppDataDirectory();
    }
    
    @AfterEach
    public void tearDown() {
        this.baseAppDataDir = null;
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
