package io.helidon.extensions.a2a.core;

import java.util.List;

import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMessageRole;
import io.helidon.extensions.a2a.model.A2AMessageSendRequest;
import io.helidon.extensions.a2a.model.A2ARequestEnvelope;
import io.helidon.extensions.a2a.model.A2ATaskQueryRequest;
import io.helidon.extensions.a2a.model.A2ATextPart;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2ARequestValidatorTest {
    @Test
    void shouldAcceptValidSendMessageEnvelope() {
        var envelope = A2ARequestEnvelope.<A2AMessageSendRequest>builder()
                .requestId("1")
                .method("message/send")
                .params(A2AMessageSendRequest.create(A2AMessage.create("msg-1",
                                                                       A2AMessageRole.USER,
                                                                       List.of(A2ATextPart.create("hello")),
                                                                       null,
                                                                       null)))
                .build();

        assertDoesNotThrow(() -> A2ARequestValidator.validate(envelope));
    }

    @Test
    void shouldRejectUnexpectedParamsType() {
        var envelope = A2ARequestEnvelope.<A2AMessageSendRequest>builder()
                .requestId("1")
                .method("tasks/get")
                .params(A2AMessageSendRequest.create(A2AMessage.create("msg-1",
                                                                       A2AMessageRole.USER,
                                                                       List.of(A2ATextPart.create("hello")),
                                                                       null,
                                                                       null)))
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2ARequestValidator.validate(envelope));

        assertEquals("Method tasks/get requires params of type A2ATaskQueryRequest", exception.getMessage());
    }

    @Test
    void shouldRejectUnknownMethod() {
        var envelope = A2ARequestEnvelope.<A2ATaskQueryRequest>builder()
                .requestId("1")
                .method("tasks/unknown")
                .params(A2ATaskQueryRequest.create("task-1"))
                .build();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2ARequestValidator.validate(envelope));

        assertEquals("Unsupported method: tasks/unknown", exception.getMessage());
    }
}
