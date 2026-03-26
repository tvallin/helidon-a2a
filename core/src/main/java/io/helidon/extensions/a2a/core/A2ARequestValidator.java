package io.helidon.extensions.a2a.core;

import java.util.Objects;

import io.helidon.extensions.a2a.model.A2AMessageSendRequest;
import io.helidon.extensions.a2a.model.A2AMethod;
import io.helidon.extensions.a2a.model.A2ARequestEnvelope;
import io.helidon.extensions.a2a.model.A2ATaskCancelRequest;
import io.helidon.extensions.a2a.model.A2ATaskListRequest;
import io.helidon.extensions.a2a.model.A2ATaskQueryRequest;
import io.helidon.extensions.a2a.model.A2ATaskSubscriptionRequest;

public final class A2ARequestValidator {
    private A2ARequestValidator() {
    }

    /**
     * Validates a request envelope against its method contract.
     *
     * @param envelope request envelope
     */
    public static void validate(A2ARequestEnvelope<?> envelope) {
        Objects.requireNonNull(envelope, "envelope must not be null");
        A2AMethod method = A2AMethod.fromWireName(envelope.method());
        Object params = envelope.params();

        switch (method) {
        case SEND_MESSAGE, SEND_STREAMING_MESSAGE -> requireParams(method, params, A2AMessageSendRequest.class);
        case GET_TASK -> requireParams(method, params, A2ATaskQueryRequest.class);
        case LIST_TASKS -> requireParams(method, params, A2ATaskListRequest.class);
        case CANCEL_TASK -> requireParams(method, params, A2ATaskCancelRequest.class);
        case SUBSCRIBE_TO_TASK -> requireParams(method, params, A2ATaskSubscriptionRequest.class);
        default -> throw new IllegalArgumentException("Unsupported method: " + method.wireName());
        }
    }

    /** Validates the provided value. */
    private static void requireParams(A2AMethod method, Object params, Class<?> expectedType) {
        if (!expectedType.isInstance(params)) {
            throw new IllegalArgumentException("Method " + method.wireName()
                                                       + " requires params of type "
                                                       + expectedType.getSimpleName());
        }
    }
}
