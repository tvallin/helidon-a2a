package io.helidon.extensions.a2a.tck;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2aTckRunnerMainTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldRejectMissingTckHome() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                          () -> A2aTckRunnerMain.validateConfig(new A2aTckConfig(null,
                                                                                                                 "0.3.0.beta3",
                                                                                                                 "mandatory",
                                                                                                                 8080,
                                                                                                                 "python3",
                                                                                                                 tempDir.resolve("report.json"),
                                                                                                                 false,
                                                                                                                 false,
                                                                                                                 false,
                                                                                                                 false)));

        assertEquals("Missing required system property: a2a.tck.home", exception.getMessage());
    }

    @Test
    void shouldRejectMissingRunnerScript() throws Exception {
        Path tckHome = tempDir.resolve("a2a-tck");
        Files.createDirectories(tckHome);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                          () -> A2aTckRunnerMain.validateConfig(new A2aTckConfig(tckHome,
                                                                                                                 "0.3.0.beta3",
                                                                                                                 "mandatory",
                                                                                                                 8080,
                                                                                                                 "python3",
                                                                                                                 tempDir.resolve("report.json"),
                                                                                                                 false,
                                                                                                                 false,
                                                                                                                 false,
                                                                                                                 false)));

        assertEquals("A2A TCK runner script not found: " + tckHome.resolve("run_tck.py"), exception.getMessage());
    }

    @Test
    void shouldAcceptValidConfiguration() throws Exception {
        Path tckHome = tempDir.resolve("a2a-tck");
        Files.createDirectories(tckHome);
        Files.createFile(tckHome.resolve("run_tck.py"));

        A2aTckRunnerMain.validateConfig(new A2aTckConfig(tckHome,
                                                         "0.3.0.beta3",
                                                         "mandatory",
                                                         8080,
                                                         "python3",
                                                         tempDir.resolve("report.json"),
                                                         false,
                                                         false,
                                                         false,
                                                         false));
    }

    @Test
    void shouldLoadPinnedTckRefFromSystemProperty() {
        String originalRef = System.getProperty("a2a.tck.ref");
        try {
            System.setProperty("a2a.tck.ref", "0.3.0.beta3");

            A2aTckConfig config = A2aTckRunnerMain.loadConfig(tempDir);

            assertEquals("0.3.0.beta3", config.tckRef());
        } finally {
            if (originalRef == null) {
                System.clearProperty("a2a.tck.ref");
            } else {
                System.setProperty("a2a.tck.ref", originalRef);
            }
        }
    }
}
