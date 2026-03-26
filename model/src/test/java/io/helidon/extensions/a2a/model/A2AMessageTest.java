package io.helidon.extensions.a2a.model;

import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class A2AMessageTest {
    @Test
    void shouldCreateMessageAndPart() {
        A2AMessage message = A2AMessage.create("msg-1",
                                      A2AMessageRole.USER,
                                      List.of(A2ATextPart.create("hello")),
                                      null,
                                      "ctx-1");

        assertEquals("msg-1", message.messageId());
        assertEquals(A2AMessageRole.USER, message.role());
        assertEquals(1, message.parts().size());
        assertEquals("text", message.parts().getFirst().kind());
        assertEquals("hello", ((A2ATextPart) message.parts().getFirst()).text());
    }

    @Test
    void shouldRejectBlankMessageId() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AMessage.create(" ",
                                                                           A2AMessageRole.USER,
                                                                           List.of(A2ATextPart.create("hello")),
                                                                           null,
                                                                           null));

        assertEquals("messageId must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectEmptyParts() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                                                         () -> A2AMessage.create("msg-1",
                                                                           A2AMessageRole.USER,
                                                                           List.of(),
                                                                           null,
                                                                           null));

        assertEquals("parts must not be empty", exception.getMessage());
    }
}
