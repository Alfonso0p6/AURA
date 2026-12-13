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
    }

    @BeforeAll
    public static void setUpClass() {
        initialOsName = System.getProperty("os.name");
        initialUserHome = System.getProperty("user.home");
        assertNotNull(initialUserHome, "La property user.home deve essere valorizzata");
    }

    @AfterAll
    public static void tearDownClass() {
        if (initialOsName != null) {
            System.setProperty("os.name", initialOsName);
        }
        if (initialUserHome != null) {
            System.setProperty("user.home", initialUserHome);
        }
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
        this.osName = null;
        this.userHome = null;
        this.baseAppDataDir = null;
    }

    /**
     * Test of getAppDataDirectory method, of class AppPaths.
     */
    @Test
    public void testGetAppDataDirectory() {
        Path expResult;

        if (osName.contains("win")) {
            String appData = System.getenv("APPDATA");
            expResult = (appData != null && !appData.trim().isEmpty())
                    ? Paths.get(appData, "AURA")
                    : Paths.get(userHome, "AppData", "Roaming", "AURA");
        } else if (osName.contains("mac")) {
            expResult = Paths.get(userHome, "Library", "Application Support", "AURA");
        } else {
            String xdgDataHome = System.getenv("XDG_DATA_HOME");
            expResult = (xdgDataHome != null && !xdgDataHome.trim().isEmpty())
                    ? Paths.get(xdgDataHome, "aura")
                    : Paths.get(userHome, ".local", "share", "aura");
        }

        Path result = AppPaths.getAppDataDirectory();
        assertNotNull(result);
        assertEquals(expResult, result);
    }

    /**
     * Test of getArchivioDirectory method, of class AppPaths.
     */
    @Test
    public void testGetArchivioDirectory() {
        Path expResult = baseAppDataDir.resolve("archivio");
        Path result = AppPaths.getArchivioDirectory();
        assertEquals(expResult, result);
    }

    /**
     * Test of getLockFilePath method, of class AppPaths.
     */
    @Test
    public void testGetLockFilePath() {
        Path expResult = baseAppDataDir.resolve("aura.lock");
        Path result = AppPaths.getLockFilePath();
        assertEquals(expResult, result);
    }
}