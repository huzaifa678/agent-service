package com.project.agent.adapter.out.persistence.conversation;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

/**
 * Read-model repository for a conversation's messages, queried directly (ascending by
 * position) so a page can be served without loading the whole Conversation aggregate.
 */
public interface MessageJpaRepository extends JpaRepository<MessageJpaEntity, UUID> {

    List<MessageJpaEntity> findByConversationIdOrderByPositionAsc(UUID conversationId, Pageable pageable);
}
