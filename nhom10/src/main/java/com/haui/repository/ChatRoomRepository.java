package com.haui.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.haui.model.ChatRoom;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

}
