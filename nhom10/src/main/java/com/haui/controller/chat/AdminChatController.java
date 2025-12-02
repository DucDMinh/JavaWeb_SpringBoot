package com.haui.controller.chat;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.haui.model.ChatMessage;
import com.haui.model.ChatRoom;
import com.haui.repository.ChatMessageRepository;
import com.haui.repository.ChatRoomRepository;

@RestController
@RequestMapping("/api/admin/chat")
public class AdminChatController {
    @Autowired
    private ChatRoomRepository roomRepo;

    @Autowired
    private ChatMessageRepository msgRepo;

    // Danh sách room đang mở
    @GetMapping("/rooms")
    public List<ChatRoom> getAllRooms() {
        return roomRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    // Lấy lịch sử tin nhắn theo room
    @GetMapping("/messages/{roomId}")
    public List<ChatMessage> getMessages(@PathVariable Long roomId) {
        return msgRepo.findByRoomId(roomId);
    }

}
