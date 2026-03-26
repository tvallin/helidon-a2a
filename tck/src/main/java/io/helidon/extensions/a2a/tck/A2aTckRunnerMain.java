package io.helidon.extensions.a2a.tck;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import io.helidon.extensions.a2a.examples.basic.BasicAgentMain;
import io.helidon.webserver.WebServer;

public final class A2aTckRunnerMain {
    private static final Duration READINESS_TIMEOUT = Duration.ofSeconds(20);
    private static final Duration READINESS_INTERVAL = Duration.ofMillis(250);

    private A2aTckRunnerMain() {
    }

    /**
     * Starts the SUT server and executes the upstream TCK.
     *
     * @param args command-line arguments
     * @throws Exception when startup or execution fails
     */
    public static void main(String[] args) throws Exception {
        Path moduleDirectory = Path.of("").toAbsolutePath();
        A2aTckConfig config = loadConfig(moduleDirectory);
        validateConfig(config);

        WebServer server = BasicAgentMain.createServer(config.port()).start();
        try {
            URI sutUri = BasicAgentMain.baseUri(server.port());
            waitForReadiness(sutUri);
            int exitCode = runTck(config, sutUri.toString());
            if (exitCode != 0) {
                throw new IllegalStateException("A2A TCK failed with exit code " + exitCode);
            }
        } finally {
            if (server.isRunning()) {
                server.stop();
            }
        }
    }

    /** Executes the operation. */
    static A2aTckConfig loadConfig(Path moduleDirectory) {
        Path tckHome = propertyAsPath("a2a.tck.home");
        String tckRef = System.getProperty("a2a.tck.ref", "");
        String category = System.getProperty("a2a.tck.category", "mandatory");
        int port = Integer.getInteger("a2a.tck.port", 8080);
        String pythonExecutable = System.getProperty("a2a.tck.python", "python3");
        Path reportPath = propertyAsPath("a2a.tck.report");
        if (reportPath == null) {
            reportPath = A2aTckCommandFactory.defaultReportPath(moduleDirectory);
        }

        return new A2aTckConfig(tckHome,
                                tckRef,
                                category,
                                port,
                                pythonExecutable,
                                reportPath,
                                Boolean.getBoolean("a2a.tck.skipAgentCard"),
                                Boolean.getBoolean("a2a.tck.verbose"),
                                Boolean.getBoolean("a2a.tck.qualityRequired"),
                                Boolean.getBoolean("a2a.tck.featuresRequired"));
    }

    /** Performs the requested operation. */
    static void validateConfig(A2aTckConfig config) {
        if (config.tckHome() == null) {
            throw new IllegalArgumentException("Missing required system property: a2a.tck.home");
        }
        if (!Files.isDirectory(config.tckHome())) {
            throw new IllegalArgumentException("A2A TCK home does not exist: " + config.tckHome());
        }
        if (!Files.isRegularFile(config.tckHome().resolve("run_tck.py"))) {
            throw new IllegalArgumentException("A2A TCK runner script not found: " + config.tckHome().resolve("run_tck.py"));
        }
    }

    static void waitForReadiness(URI sutUri) throws IOException, InterruptedException {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder(sutUri.resolve("/.well-known/agent-card.json"))
                .timeout(Duration.ofSeconds(2))
                .GET()
                .build();

        Instant deadline = Instant.now().plus(READINESS_TIMEOUT);
        while (Instant.now().isBefore(deadline)) {
            try {
                HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
                if (response.statusCode() == 200) {
                    return;
                }
            } catch (IOException ignored) {
                // Server is not ready yet.
            }
            Thread.sleep(READINESS_INTERVAL.toMillis());
        }

        throw new IllegalStateException("Timed out waiting for A2A server readiness at " + sutUri);
    }

    static int runTck(A2aTckConfig config, String sutUrl) throws IOException, InterruptedException {
        Files.createDirectories(config.reportPath().getParent());
        List<String> command = new A2aTckCommandFactory().create(config, sutUrl);
        Process process = new ProcessBuilder(command)
                .directory(config.tckHome().toFile())
                .inheritIO()
                .start();
        return process.waitFor();
    }

    /** Executes the operation. */
    private static Path propertyAsPath(String propertyName) {
        String value = System.getProperty(propertyName);
        return value == null || value.isBlank() ? null : Path.of(value);
    }
}
