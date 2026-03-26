package io.helidon.extensions.a2a.core;

import io.helidon.extensions.a2a.model.A2AMethod;

public final class A2AAllowAllSecurityProvider implements A2ASecurityProvider {
    @Override
    public void authorize(A2AMethod method) {
        // No-op.
    }
}
