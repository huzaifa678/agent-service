package com.project.agent.adapter.out.persistence.conversation;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data repository for {@link ConversationJpaEntity}. */
public interface ConversationJpaRepository extends JpaRepository<ConversationJpaEntity, UUID> {

    List<ConversationJpaEntity> findByUserId(UUID userId);

    /**
     * Detail read: fetch the conversation together with its messages in a single query.
     * The collection is LAZY, so without this graph the mapper would trigger a second
     * (batched) select; the graph left-join-fetches messages up front for the one aggregate.
     */
    @EntityGraph(attributePaths = "messages")
    Optional<ConversationJpaEntity> findById(UUID id);

    /**
     * List-view projection: selects conversation summary columns and computes the message count
     * with {@code size(c.messages)} (a correlated COUNT subquery) instead of loading the message
     * rows. One query, no per-conversation fetch.
     */
    @Query("""
            select c.id as id,
                   c.tenantId as tenantId,
                   c.userId as userId,
                   c.title as title,
                   c.status as status,
                   size(c.messages) as messageCount,
                   c.createdAt as createdAt,
                   c.updatedAt as updatedAt
            from ConversationJpaEntity c
            where c.userId = :userId
            order by c.updatedAt desc
            """)
    List<ConversationSummaryView> findSummariesByUserId(@Param("userId") UUID userId);
}
