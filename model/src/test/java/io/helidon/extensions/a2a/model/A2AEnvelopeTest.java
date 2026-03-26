package io.helidon.extensions.a2a.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AEnvelopeTest {
    @Test
    void shouldCreateRequestAndResponses() {
        A2AMessageSendRequest request = A2AMessageSendRequest.create(A2AMessage.create("msg-1",
                                                                        A2AMessageRole.USER,
                                                                        java.util.List.of(A2ATextPart.create("hello")),
                                                                        null,
                                                                        null));
        A2ARequestEnvelope<A2AMessageSendRequest> envelope = A2ARequestEnvelope.<A2AMessageSendRequest>builder()
                .requestId("1")
                .method("message/send")
                .params(request)
                .build();
        A2ASuccessResponse<String> success = A2ASuccessResponse.<String>builder()
                .requestId("1")
                .result("ok")
                .build();
        A2AErrorResponse error = A2AErrorResponse.create("1", A2AError.create(-32602, "invalid params"));

        assertEquals("1", envelope.requestId());
        assertEquals("message/send", envelope.method());
        assertEquals("ok", success.result());
        assertEquals(-32602, error.error().code());
    }

    @Test
    void shouldRejectBlankRequestId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2ASuccessResponse.<String>builder()
                                                                 .requestId(" ")
                                                                 .result("ok")
                                                                 .build());

        assertEquals("requestId must not be blank", exception.getMessage());
    }
}
