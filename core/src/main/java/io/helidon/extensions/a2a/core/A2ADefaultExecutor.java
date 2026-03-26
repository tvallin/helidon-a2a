package io.helidon.extensions.a2a.core;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;

import io.helidon.extensions.a2a.model.A2AArtifact;
import io.helidon.extensions.a2a.model.A2AMessage;
import io.helidon.extensions.a2a.model.A2AMethod;
import io.helidon.extensions.a2a.model.A2AStreamingEvent;
import io.helidon.extensions.a2a.model.A2ATask;
import io.helidon.extensions.a2a.model.A2ATaskArtifactUpdateEvent;
import io.helidon.extensions.a2a.model.A2ATaskCompletedEvent;
import io.helidon.extensions.a2a.model.A2ATaskState;
import io.helidon.extensions.a2a.model.A2ATaskStatus;
import io.helidon.extensions.a2a.model.A2ATaskStatusUpdateEvent;

public final class A2ADefaultExecutor implements A2AExecutor {
    private final A2AAgent agent;
    private final A2ATaskRepository taskRepository;
    private final A2AMessageIdRepository messageIdRepository;
    private final A2ATaskEventPublisher eventPublisher;
    private final A2ASecurityProvider securityProvider;
    private final Clock clock;

    /**
     * Creates a new executor with in-memory collaborators.
     *
     * @param agent agent implementation
     */
    public A2ADefaultExecutor(A2AAgent agent) {
        this(agent,
             new A2AInMemoryTaskRepository(),
             new A2AInMemoryMessageIdRepository(),
             new A2AInMemoryTaskEventPublisher(),
             new A2AAllowAllSecurityProvider(),
             Clock.systemUTC());
    }

    /** Creates a new instance. */
    A2ADefaultExecutor(A2AAgent agent,
                       A2ATaskRepository taskRepository,
                       A2AMessageIdRepository messageIdRepository,
                       A2ATaskEventPublisher eventPublisher,
                       A2ASecurityProvider securityProvider,
                       Clock clock) {
        this.agent = Objects.requireNonNull(agent, "agent must not be null");
        this.taskRepository = Objects.requireNonNull(taskRepository, "taskRepository must not be null");
        this.messageIdRepository = Objects.requireNonNull(messageIdRepository, "messageIdRepository must not be null");
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher must not be null");
        this.securityProvider = Objects.requireNonNull(securityProvider, "securityProvider must not be null");
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    @Override
    public A2ATask submit(A2AMessage message) {
        securityProvider.authorize(A2AMethod.SEND_MESSAGE);
        return existingTask(message).orElseGet(() -> execute(message, null));
    }

    @Override
    public void submitStreaming(A2AMessage message, Consumer<A2AStreamingEvent> consumer) {
        securityProvider.authorize(A2AMethod.SEND_STREAMING_MESSAGE);
        Objects.requireNonNull(consumer, "consumer must not be null");
        var existingTask = existingTask(message);
        if (existingTask.isPresent()) {
            eventPublisher.history(existingTask.get().taskId()).forEach(consumer);
            return;
        }
        execute(message, consumer);
    }

    @Override
    public A2ATask getTask(String taskId) {
        securityProvider.authorize(A2AMethod.GET_TASK);
        return taskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown taskId: " + taskId));
    }

    @Override
    public List<A2ATask> listTasks() {
        securityProvider.authorize(A2AMethod.LIST_TASKS);
        return taskRepository.list();
    }

    @Override
    public A2ATask cancelTask(String taskId) {
        securityProvider.authorize(A2AMethod.CANCEL_TASK);
        A2ATask task = getTask(taskId);
        A2ATaskStateTransitions.requireTransition(task.status().state(), A2ATaskState.CANCELED);
        A2ATaskStatus canceledStatus = A2ATaskStatus.create(A2ATaskState.CANCELED, task.status().message(), now());
        A2ATask canceledTask = A2ATask.create(task.taskId(),
                                     task.contextId(),
                                     canceledStatus,
                                     task.artifacts(),
                                     task.history());
        taskRepository.save(canceledTask);
        publish(A2ATaskStatusUpdateEvent.create(taskId, canceledStatus), null);
        return canceledTask;
    }

    @Override
    public void subscribe(String taskId, Consumer<A2AStreamingEvent> consumer) {
        securityProvider.authorize(A2AMethod.SUBSCRIBE_TO_TASK);
        Objects.requireNonNull(consumer, "consumer must not be null");
        eventPublisher.history(taskId).forEach(consumer);
        eventPublisher.subscribe(taskId, consumer);
    }

    /** Executes the operation. */
    private java.util.Optional<A2ATask> existingTask(A2AMessage message) {
        return messageIdRepository.taskId(message.messageId())
                .flatMap(taskRepository::findById);
    }

    /** Executes the operation. */
    private A2ATask execute(A2AMessage message, Consumer<A2AStreamingEvent> directConsumer) {
        String taskId = "task-" + UUID.randomUUID();
        String contextId = message.contextId() == null || message.contextId().isBlank() ? taskId : message.contextId();
        A2AMessage normalizedMessage = A2AMessage.create(message.messageId(),
                                                message.role(),
                                                message.parts(),
                                                taskId,
                                                contextId);

        messageIdRepository.register(normalizedMessage.messageId(), taskId);

        List<A2AMessage> history = new ArrayList<>();
        history.add(normalizedMessage);

        A2ATaskStatus submittedStatus = A2ATaskStatus.create(A2ATaskState.SUBMITTED, normalizedMessage, now());
        taskRepository.save(A2ATask.create(taskId, contextId, submittedStatus, List.of(), List.copyOf(history)));
        publish(A2ATaskStatusUpdateEvent.create(taskId, submittedStatus), directConsumer);

        A2ATaskStatus workingStatus = A2ATaskStatus.create(A2ATaskState.WORKING, normalizedMessage, now());
        taskRepository.save(A2ATask.create(taskId, contextId, workingStatus, List.of(), List.copyOf(history)));
        publish(A2ATaskStatusUpdateEvent.create(taskId, workingStatus), directConsumer);

        A2AAgentResult result = agent.respond(new A2AAgentRequest(taskId, contextId, normalizedMessage, List.copyOf(history)));
        A2AMessage responseMessage = result.message();
        history.add(responseMessage);

        List<A2AArtifact> artifacts = result.artifacts();
        A2ATaskStatus completedStatus = A2ATaskStatus.create(A2ATaskState.COMPLETED, responseMessage, now());
        A2ATask completedTask = A2ATask.create(taskId, contextId, completedStatus, artifacts, List.copyOf(history));
        taskRepository.save(completedTask);

        for (A2AArtifact artifact : artifacts) {
            publish(A2ATaskArtifactUpdateEvent.create(taskId, artifact), directConsumer);
        }
        publish(A2ATaskCompletedEvent.create(taskId, completedStatus), directConsumer);
        return completedTask;
    }

    /** Performs the requested operation. */
    private void publish(A2AStreamingEvent event, Consumer<A2AStreamingEvent> directConsumer) {
        eventPublisher.publish(event);
        if (directConsumer != null) {
            directConsumer.accept(event);
        }
    }

    /** Executes the operation. */
    private Instant now() {
        return Instant.now(clock);
    }
}
