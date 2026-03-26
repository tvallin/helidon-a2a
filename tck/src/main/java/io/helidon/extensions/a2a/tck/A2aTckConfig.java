package io.helidon.extensions.a2a.tck;

import java.nio.file.Path;

record A2aTckConfig(Path tckHome,
                    String tckRef,
                    String category,
                    int port,
                    String pythonExecutable,
                    Path reportPath,
                    boolean skipAgentCard,
                    boolean verbose,
                    boolean qualityRequired,
                    boolean featuresRequired) {
}
