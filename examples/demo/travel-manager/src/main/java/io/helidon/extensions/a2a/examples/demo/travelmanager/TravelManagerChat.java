package io.helidon.extensions.a2a.examples.demo.travelmanager;

import io.helidon.integrations.langchain4j.Ai;

import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

@Ai.Service
@Ai.ChatModel("ollama-chat-model")
@Ai.Tools(TravelManagerTool.class)
interface TravelManagerChat {

    @UserMessage("""
            The user wants help with travel booking.
            {{request}}
            """)
    String answer(@V("request") String request);
}
