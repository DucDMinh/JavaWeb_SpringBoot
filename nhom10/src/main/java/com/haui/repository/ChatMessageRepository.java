package com.haui.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.haui.model.ChatMessage;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByRoomId(Long roomId);
}
