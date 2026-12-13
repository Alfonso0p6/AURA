package it.unisa.diem.aura.persistence;

import it.unisa.diem.aura.exceptions.PersistenzaException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InstanceLockManagerTest {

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
    public void setUp() throws IOException {
        this.testRunDir = Files.createTempDirectory("aura-lock-manager-test-" + UUID.randomUUID());
        this.lockFilePath = testRunDir.resolve("nested").resolve("aura.lock");
        this.instance1 = new InstanceLockManager(lockFilePath);
        this.instance2 = new InstanceLockManager(lockFilePath);
    }

    @AfterEach
    public void tearDown() {
    }

    /**
     * Test of acquisisciLock method, of class InstanceLockManager.
     */
    @Test
    public void testAcquisisciLock() throws IOException {
        IllegalArgumentException nullEx = assertThrows(
                IllegalArgumentException.class,
                () -> new InstanceLockManager(null)
        );
        assertNotNull(nullEx);

        assertFalse(Files.exists(lockFilePath));
        assertTrue(instance1.acquisisciLock());
        try {
            assertTrue(Files.exists(lockFilePath));
            assertTrue(instance1.acquisisciLock());
            assertFalse(instance2.acquisisciLock());
        } finally {
            instance1.rilasciaLock();
        }

        Files.createDirectories(testRunDir);
        InstanceLockManager managerSuDirectory = new InstanceLockManager(testRunDir);
        PersistenzaException dirEx = assertThrows(
                PersistenzaException.class,
                managerSuDirectory::acquisisciLock
        );
        assertNotNull(dirEx);
    }

    /**
     * Test of rilasciaLock method, of class InstanceLockManager.
     */
    @Test
    public void testRilasciaLock() {
        assertDoesNotThrow(() -> instance1.rilasciaLock());

        assertTrue(instance1.acquisisciLock());
        try {
            assertFalse(instance2.acquisisciLock());
        } finally {
            instance1.rilasciaLock();
        }

        assertTrue(instance2.acquisisciLock());
        instance2.rilasciaLock();
    }
}