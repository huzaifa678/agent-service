package com.project.agent.adapter.out.persistence.conversation;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data interface projection for the conversation list view. The query selects these
 * scalars directly (with {@code size(messages)} computed as a correlated count in SQL), so no
 * {@link MessageJpaEntity} rows are loaded — this is what avoids the N+1 the full-entity path
 * incurred. {@code messageCount} is typed as {@code long} to absorb whatever integer type the
 * dialect returns for {@code size()}; the adapter narrows it to {@code int}.
 */
public interface ConversationSummaryView {

    UUID getId();

    UUID getTenantId();

    UUID getUserId();

    String getTitle();

    String getStatus();

    long getMessageCount();

    Instant getCreatedAt();

    Instant getUpdatedAt();
}
