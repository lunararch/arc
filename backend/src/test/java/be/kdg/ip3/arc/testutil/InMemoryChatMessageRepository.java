package be.kdg.ip3.arc.testutil;

import be.kdg.ip3.arc.chat.domain.ChatMessage;
import be.kdg.ip3.arc.chat.domain.ChatMessageRepository;
import be.kdg.ip3.arc.chat.shared.ChatMessageId;
import be.kdg.ip3.arc.chat.shared.ChatRoomId;
import be.kdg.ip3.arc.shared.ArcDateTime;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryChatMessageRepository implements ChatMessageRepository {

    private final Map<String, ChatMessage> messages = new ConcurrentHashMap<>();

    @Override
    public ChatMessage save(ChatMessage message) {
        messages.put(message.getId().id(), message);
        return message;
    }

    @Override
    public Optional<ChatMessage> findById(ChatMessageId id) {
        return Optional.ofNullable(messages.get(id.id()));
    }

    @Override
    public void delete(ChatMessage message) {
        messages.remove(message.getId().id());
    }

    @Override
    public List<ChatMessage> findByChatRoomIdWithPagination(ChatRoomId chatRoomId, int limit, int offset) {
        return messages.values().stream()
                .filter(m -> m.getChatRoomId().equals(chatRoomId))
                .sorted(Comparator.comparing(m -> m.getSentAt().dateTime()))
                .skip(offset)
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public List<ChatMessage> findByChatRoomIdAfter(ChatRoomId chatRoomId, ArcDateTime after) {
        return messages.values().stream()
                .filter(m -> m.getChatRoomId().equals(chatRoomId))
                .filter(m -> m.getSentAt().dateTime().isAfter(after.dateTime()))
                .sorted(Comparator.comparing(m -> m.getSentAt().dateTime()))
                .collect(Collectors.toList());
    }

    @Override
    public long countByChatRoomId(ChatRoomId chatRoomId) {
        return messages.values().stream()
                .filter(m -> m.getChatRoomId().equals(chatRoomId))
                .count();
    }

    @Override
    public void deleteAllByChatRoomId(ChatRoomId chatRoomId) {
        List<String> toRemove = messages.values().stream()
                .filter(m -> m.getChatRoomId().equals(chatRoomId))
                .map(m -> m.getId().id())
                .toList();
        toRemove.forEach(messages::remove);
    }

    public void clear() {
        messages.clear();
    }

    public int count() {
        return messages.size();
    }

    public List<ChatMessage> findAll() {
        return new ArrayList<>(messages.values());
    }
}
