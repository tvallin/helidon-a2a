package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Prototype;

final class A2ATaskListRequestSupport {
    private A2ATaskListRequestSupport() {
    }

    @Prototype.PrototypeFactoryMethod
    static A2ATaskListRequest create(Integer limit, String cursor) {
        if (limit != null && limit < 1) {
            throw new IllegalArgumentException("limit must be greater than zero");
        }
        A2ATaskListRequest.Builder builder = A2ATaskListRequest.builder();
        if (limit != null) {
            builder.limit(limit);
        }
        if (cursor != null) {
            builder.cursor(cursor);
        }
        return builder.build();
    }
}
