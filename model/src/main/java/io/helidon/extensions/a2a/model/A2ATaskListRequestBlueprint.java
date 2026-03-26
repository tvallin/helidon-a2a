package io.helidon.extensions.a2a.model;

import io.helidon.builder.api.Option;
import io.helidon.builder.api.Prototype;

/**
 * Paged task-list request payload.
 */
@Prototype.Blueprint
@Prototype.CustomMethods(A2ATaskListRequestSupport.class)
interface A2ATaskListRequestBlueprint {
    /**
     * Maximum number of tasks to return.
     *
     * @return page size limit or {@code null}
     */
    @Option.DefaultCode("null")
    Integer limit();

    /**
     * Pagination cursor pointing after the last seen task.
     *
     * @return pagination cursor or {@code null}
     */
    @Option.DefaultCode("null")
    String cursor();
}
