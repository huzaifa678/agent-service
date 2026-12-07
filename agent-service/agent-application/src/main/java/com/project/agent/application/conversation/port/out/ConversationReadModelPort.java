package com.project.agent.application.conversation.port.out;

import com.project.agent.application.conversation.port.in.ConversationSummary;
import com.project.agent.domain.conversation.Conversation;
import com.project.agent.domain.message.Message;
import com.project.agent.domain.vo.identity.ConversationId;
import com.project.agent.domain.vo.identity.UserId;

import java.util.List;
import java.util.Optional;

/**
 * Outbound port for reading conversations from the read-model projection. The query side
 * depends on this rather than on the event-sourced write repository, so reads are served
 * from the materialised tables (and pgvector) without replaying events.
 */
public interface ConversationReadModelPort {

    Optional<Conversation> findById(ConversationId id);

    /** Full aggregates for a user — used by the event-sourced write repository. */
    List<Conversation> findByUserId(UserId userId);

    /**
     * Summary rows for the list view (no messages loaded). The query side uses this instead of
     * {@link #findByUserId} so listing conversations stays a single, N+1-free query.
     */
    List<ConversationSummary> findSummariesByUserId(UserId userId);

    /**
     * A page of a conversation's messages, ascending by position, served directly from the
     * read-model {@code messages} table without materialising the whole aggregate.
     */
    List<Message> findMessages(ConversationId id, int page, int size);
}
