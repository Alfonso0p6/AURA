package it.unisa.diem.aura.persistence;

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

public class InstanceLockManagerTest {

    private static Path classTempDir;

    private Path testRunDir;
    private Path lockFilePath;
    private InstanceLockManager instance1;
    private InstanceLockManager instance2;

    public InstanceLockManagerTest() {
    }

    @BeforeAll
    public static void setUpClass() throws IOException {
        classTempDir = Files.createTempDirectory("aura-lock-manager-test-");
    }

    @AfterAll
    public static void tearDownClass() {
        eliminaRicorsivamente(classTempDir);
    }

    @BeforeEach
    public void setUp() {
        this.testRunDir = classTempDir.resolve("run-" + UUID.randomUUID());
        this.lockFilePath = testRunDir.resolve("nested").resolve("aura.lock");
        this.instance1 = new InstanceLockManager(lockFilePath);
        this.instance2 = new InstanceLockManager(lockFilePath);
    }

    @AfterEach
    public void tearDown() {
        if (instance1 != null) {
            instance1.rilasciaLock();
        }
        if (instance2 != null) {
            instance2.rilasciaLock();
        }
        eliminaRicorsivamente(this.testRunDir);

        this.instance1 = null;
        this.instance2 = null;
        this.lockFilePath = null;
        this.testRunDir = null;
    }

    private static void eliminaRicorsivamente(Path radice) {
        if (radice != null && Files.exists(radice)) {
            try (Stream<Path> walk = Files.walk(radice)) {
                walk.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        });
            } catch (IOException ignored) {
            }
        }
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
        assertTrue(Files.exists(lockFilePath));

        assertTrue(instance1.acquisisciLock());
        assertFalse(instance2.acquisisciLock());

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
        assertFalse(instance2.acquisisciLock());

        instance1.rilasciaLock();
        assertTrue(instance2.acquisisciLock());
    }
}