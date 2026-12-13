package it.unisa.diem.aura.app;

import it.unisa.diem.aura.persistence.InstanceLockManager;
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

public class SingleInstanceGuardTest {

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
    public void setUp() throws IOException {
        this.testRunDir = Files.createTempDirectory("aura-single-instance-guard-test-" + UUID.randomUUID());
        this.lockFilePath = testRunDir.resolve("aura.lock");
        InstanceLockManager lockManager1 = new InstanceLockManager(lockFilePath);
        InstanceLockManager lockManager2 = new InstanceLockManager(lockFilePath);
        this.guard1 = new SingleInstanceGuard(lockManager1);
        this.guard2 = new SingleInstanceGuard(lockManager2);
    }

    @AfterEach
    public void tearDown() {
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