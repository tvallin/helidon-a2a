package io.helidon.extensions.a2a.core;

import io.helidon.extensions.a2a.model.A2AMethod;

/**
 * Authorizes protocol method execution.
 */
@FunctionalInterface
public interface A2ASecurityProvider {
    /**
     * Authorizes invocation of a method.
     *
     * @param method method being invoked
     */
    void authorize(A2AMethod method);
}
