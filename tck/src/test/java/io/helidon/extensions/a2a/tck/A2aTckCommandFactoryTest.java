package io.helidon.extensions.a2a.tck;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class A2aTckCommandFactoryTest {
    @Test
    void shouldBuildBaseCommand() {
        A2aTckConfig config = new A2aTckConfig(Path.of("/tmp/a2a-tck"),
                                               "0.3.0.beta3",
                                               "mandatory",
                                               8080,
                                               "python3",
                                               Path.of("/tmp/report.json"),
                                               false,
                                               false,
                                               false,
                                               false);

        List<String> command = new A2aTckCommandFactory().create(config, "http://127.0.0.1:8080");

        assertEquals("python3", command.get(0));
        assertEquals("/tmp/a2a-tck/run_tck.py", command.get(1));
        assertTrue(command.contains("--sut-url"));
        assertTrue(command.contains("http://127.0.0.1:8080"));
        assertTrue(command.contains("--category"));
        assertTrue(command.contains("mandatory"));
        assertTrue(command.contains("--compliance-report"));
        assertTrue(command.contains("/tmp/report.json"));
    }

    @Test
    void shouldAddOptionalFlags() {
        A2aTckConfig config = new A2aTckConfig(Path.of("/tmp/a2a-tck"),
                                               "0.3.0.beta3",
                                               "all",
                                               8080,
                                               "python3",
                                               Path.of("/tmp/report.json"),
                                               true,
                                               true,
                                               true,
                                               true);

        List<String> command = new A2aTckCommandFactory().create(config, "http://127.0.0.1:8080");

        assertTrue(command.contains("--skip-agent-card"));
        assertTrue(command.contains("--verbose"));
        assertTrue(command.contains("--quality-required"));
        assertTrue(command.contains("--features-required"));
    }

    @Test
    void shouldBuildDefaultReportPathUnderTarget() {
        Path reportPath = A2aTckCommandFactory.defaultReportPath(Path.of("/workspace/helidon-a2a/tck"));

        assertEquals("/workspace/helidon-a2a/tck/target/a2a-tck-report.json", reportPath.toString());
    }
}
