package com.project.agent.adapter.in.rest.conversation;

import com.project.agent.adapter.in.rest.dto.ConversationResponse;
import com.project.agent.adapter.in.rest.dto.MessageResponse;
import com.project.agent.adapter.in.rest.mapper.RestMapper;
import com.project.agent.application.conversation.port.in.ConversationQueries;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST adapter for the conversation read endpoints (get by id, list by user, list
 * messages) under {@code /api/v1/agent/conversations}.
 */
@RestController
@RequestMapping("/api/v1/agent/conversations")
@RequiredArgsConstructor
public class ConversationQueryController {

    private static final int DEFAULT_PAGE_SIZE = 50;

    private final ConversationQueries conversationQueries;

    private final RestMapper mapper;

    @GetMapping("/{id}")
    public ConversationResponse get(
            @PathVariable UUID id
    ) {

        return mapper.toResponse(
                conversationQueries.getById(id)
        );
    }

    @GetMapping(params = "userId")
    public List<ConversationResponse> byUser(
            @RequestParam UUID userId
    ) {

        return conversationQueries
                .byUser(userId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @GetMapping("/{id}/messages")
    public List<MessageResponse> messages(
            @PathVariable UUID id,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {

        // No paging params → unchanged behaviour (all messages). Either param present →
        // serve a single page straight from the read model (page defaults 0, size 50).
        var messages = (page == null && size == null)
                ? conversationQueries.messages(id)
                : conversationQueries.messages(id, page == null ? 0 : page, size == null ? DEFAULT_PAGE_SIZE : size);

        return messages.stream()
                .map(mapper::toResponse)
                .toList();
    }
}
