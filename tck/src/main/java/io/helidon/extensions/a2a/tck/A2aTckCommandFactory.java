package io.helidon.extensions.a2a.tck;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

final class A2aTckCommandFactory {
    List<String> create(A2aTckConfig config, String sutUrl) {
        List<String> command = new ArrayList<>();
        command.add(config.pythonExecutable());
        command.add(config.tckHome().resolve("run_tck.py").toString());
        command.add("--sut-url");
        command.add(sutUrl);
        command.add("--category");
        command.add(config.category());
        command.add("--compliance-report");
        command.add(config.reportPath().toString());

        if (config.skipAgentCard()) {
            command.add("--skip-agent-card");
        }
        if (config.verbose()) {
            command.add("--verbose");
        }
        if (config.qualityRequired()) {
            command.add("--quality-required");
        }
        if (config.featuresRequired()) {
            command.add("--features-required");
        }

        return command;
    }

    /** Executes the operation. */
    static Path defaultReportPath(Path moduleDirectory) {
        return moduleDirectory.resolve("target").resolve("a2a-tck-report.json");
    }
}
