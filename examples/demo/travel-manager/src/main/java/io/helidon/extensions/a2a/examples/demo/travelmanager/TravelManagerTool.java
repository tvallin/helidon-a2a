package io.helidon.extensions.a2a.examples.demo.travelmanager;

import java.util.Map;

import io.helidon.service.registry.Service;

import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.UntypedAgent;
import dev.langchain4j.agentic.observability.AgentInvocationError;
import dev.langchain4j.agentic.observability.AgentListener;
import dev.langchain4j.agentic.observability.AgentRequest;
import dev.langchain4j.agentic.observability.AgentResponse;

@SuppressWarnings("ALL")
@Service.Singleton
public class TravelManagerTool {
    private static final System.Logger LOGGER = System.getLogger(TravelManagerService.class.getName());
    private final UntypedAgent client = AgenticServices.a2aBuilder("http://127.0.0.1:8091")
            .inputKeys("request")
            .outputKey("reservation")
            .listener(new LoggingAgentListener())
            .build();

    @Tool
    public String bookFlightAndHotel(String request) {
        LOGGER.log(System.Logger.Level.INFO, "bookFlightAndHotel tool invoked with request: {0}", request);
        return client.invoke(Map.of("request", request)).toString();
    }

    private static final class LoggingAgentListener implements AgentListener {
        @Override
        public void beforeAgentInvocation(AgentRequest request) {
            LOGGER.log(System.Logger.Level.INFO,
                       "langchain4j invoking agent={0} inputs={1}",
                       request.agentName(),
                       request.inputs());
        }

        @Override
        public void afterAgentInvocation(AgentResponse response) {
            LOGGER.log(System.Logger.Level.INFO,
                       "langchain4j completed agent={0} output={1}",
                       response.agentName(),
                       response.output());
        }

        @Override
        public void onAgentInvocationError(AgentInvocationError error) {
            LOGGER.log(System.Logger.Level.ERROR,
                       "langchain4j failed agent={0} message={1}",
                       error.agentName(),
                       error.error().getMessage());
        }
    }
}
