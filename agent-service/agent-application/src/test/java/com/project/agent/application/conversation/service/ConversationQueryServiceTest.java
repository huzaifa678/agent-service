package com.project.agent.application.conversation.service;

import com.project.agent.application.conversation.port.in.ConversationSummary;
import com.project.agent.application.conversation.port.out.ConversationReadModelPort;
import com.project.agent.domain.conversation.Conversation;
import com.project.agent.domain.conversation.exception.ConversationNotFoundException;
import com.project.agent.domain.message.Message;
import com.project.agent.domain.message.MessageRole;
import com.project.agent.domain.vo.ai.TokenUsage;
import com.project.agent.domain.vo.conversation.ConversationTitle;
import com.project.agent.domain.vo.conversation.MessageContent;
import com.project.agent.domain.vo.identity.ConversationId;
import com.project.agent.domain.vo.identity.MessageId;
import com.project.agent.domain.vo.identity.TenantId;
import com.project.agent.domain.vo.identity.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConversationQueryServiceTest {

    @Mock
    private ConversationReadModelPort conversationReadModel;

    @InjectMocks
    private ConversationQueryService service;

    private static Conversation conversation(UUID id) {
        return new Conversation(
                ConversationId.of(id),
                TenantId.of(UUID.randomUUID()),
                UserId.of(UUID.randomUUID()),
                ConversationTitle.of("Test")
        );
    }

    @Test
    void getById_returnsConversation() {
        UUID id = UUID.randomUUID();
        Conversation conversation = conversation(id);

        when(conversationReadModel.findById(ConversationId.of(id)))
                .thenReturn(Optional.of(conversation));

        Conversation result = service.getById(id);

        assertSame(conversation, result);
        verify(conversationReadModel).findById(ConversationId.of(id));
    }

    @Test
    void getById_notFound_throws() {
        UUID id = UUID.randomUUID();

        when(conversationReadModel.findById(ConversationId.of(id)))
                .thenReturn(Optional.empty());

        assertThrows(
                ConversationNotFoundException.class,
                () -> service.getById(id)
        );
    }

    @Test
    void byUser_returnsSummaries() {
        UUID userId = UUID.randomUUID();

        List<ConversationSummary> summaries = List.of(
                new ConversationSummary(UUID.randomUUID(), UUID.randomUUID(), userId,
                        "First", "ACTIVE", 3, Instant.now(), Instant.now()),
                new ConversationSummary(UUID.randomUUID(), UUID.randomUUID(), userId,
                        "Second", "ACTIVE", 0, Instant.now(), Instant.now())
        );

        when(conversationReadModel.findSummariesByUserId(UserId.of(userId)))
                .thenReturn(summaries);

        List<ConversationSummary> result = service.byUser(userId);

        assertEquals(2, result.size());
        assertSame(summaries, result);
        verify(conversationReadModel).findSummariesByUserId(UserId.of(userId));
    }

    @Test
    void messages_returnsConversationMessages() {
        UUID id = UUID.randomUUID();
        Conversation conversation = conversation(id);

        conversation.addMessage(new Message(
                MessageId.of(UUID.randomUUID()),
                MessageContent.of("Hello"),
                MessageRole.USER,
                TokenUsage.of(1, 0)
        ));

        conversation.addMessage(new Message(
                MessageId.of(UUID.randomUUID()),
                MessageContent.of("Hi!"),
                MessageRole.ASSISTANT,
                TokenUsage.of(2, 3)
        ));

        when(conversationReadModel.findById(ConversationId.of(id)))
                .thenReturn(Optional.of(conversation));

        List<Message> messages = service.messages(id);

        assertEquals(2, messages.size());
        assertEquals("Hello", messages.get(0).getContent().value());
        assertEquals("Hi!", messages.get(1).getContent().value());

        verify(conversationReadModel).findById(ConversationId.of(id));
    }

    @Test
    void messages_conversationNotFound_throws() {
        UUID id = UUID.randomUUID();

        when(conversationReadModel.findById(ConversationId.of(id)))
                .thenReturn(Optional.empty());

        assertThrows(
                ConversationNotFoundException.class,
                () -> service.messages(id)
        );
    }
}
