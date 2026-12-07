package com.project.agent.adapter.out.persistence.execution;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Spring Data repository for {@link AgentExecutionJpaEntity}. */
public interface AgentExecutionJpaRepository extends JpaRepository<AgentExecutionJpaEntity, UUID> {

    List<AgentExecutionJpaEntity> findByConversationId(UUID conversationId);

    /**
     * Detail read: fetch the execution together with its tool executions in a single query.
     * toolExecutions is LAZY; this graph left-join-fetches them for the one aggregate. The
     * list path (findByConversationId) intentionally stays on batch fetch, a join-fetch there
     * would cartesian-product tool rows across every execution.
     */
    @EntityGraph(attributePaths = "toolExecutions")
    Optional<AgentExecutionJpaEntity> findById(UUID id);
}
