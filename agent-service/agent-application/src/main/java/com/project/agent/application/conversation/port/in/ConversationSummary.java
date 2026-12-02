package com.project.agent.application.conversation.port.in;

import java.time.Instant;
import java.util.UUID;

/**
 * Read model for the conversation list view (CQRS query side). Carries only the summary
 * metadata the list endpoint needs — notably {@code messageCount} rather than the messages
 * themselves — so listing a user's conversations never materialises message rows. This is a
 * flat read DTO (primitives, no domain value objects): it is projected straight from the
 * {@code conversations} table and is never used to mutate state.
 */
public record ConversationSummary(
        UUID id,
        UUID tenantId,
        UUID userId,
        String title,
        String status,
        int messageCount,
        Instant createdAt,
        Instant updatedAt
) {
}
