package it.unisa.diem.aura.app;

import it.unisa.diem.aura.persistence.InstanceLockManager;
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
    public static void setUpClass() throws IOException {
        classTempDir = Files.createTempDirectory("aura-single-instance-guard-test-");
    }

    @AfterAll
    public static void tearDownClass() {
        eliminaRicorsivamente(classTempDir);
    }

    @BeforeEach
    public void setUp() {
        this.testRunDir = classTempDir.resolve("run-" + UUID.randomUUID());
        this.lockFilePath = testRunDir.resolve("aura.lock");
        InstanceLockManager lockManager1 = new InstanceLockManager(lockFilePath);
        InstanceLockManager lockManager2 = new InstanceLockManager(lockFilePath);
        this.guard1 = new SingleInstanceGuard(lockManager1);
        this.guard2 = new SingleInstanceGuard(lockManager2);
    }

    @AfterEach
    public void tearDown() {
        if (guard1 != null) {
            guard1.rilascia();
        }
        if (guard2 != null) {
            guard2.rilascia();
        }
        eliminaRicorsivamente(this.testRunDir);

        this.guard1 = null;
        this.guard2 = null;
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
     * Test of verificaEAcquisisci method, of class SingleInstanceGuard.
     */
    @Test
    public void testVerificaEAcquisisci() {
        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());
        try {
            PersistenzaException ex = assertThrows(
                    PersistenzaException.class,
                    () -> guard2.verificaEAcquisisci()
            );
            assertNotNull(ex);
        } finally {
            guard1.rilascia();
        }
    }

    /**
     * Test of rilascia method, of class SingleInstanceGuard.
     */
    @Test
    public void testRilascia() {
        assertDoesNotThrow(() -> guard1.rilascia());

        assertDoesNotThrow(() -> guard1.verificaEAcquisisci());
        try {
            PersistenzaException ex = assertThrows(
                    PersistenzaException.class,
                    () -> guard2.verificaEAcquisisci()
            );
            assertNotNull(ex);
        } finally {
            guard1.rilascia();
        }

        assertDoesNotThrow(() -> guard2.verificaEAcquisisci());
        try {
            assertTrue(Files.exists(lockFilePath));
        } finally {
            guard2.rilascia();
        }
    }
}