package com.haui.controller.chat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.haui.model.ChatRoom;
import com.haui.repository.ChatRoomRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/chat")
public class ChatRoomController {
    @Autowired
    private ChatRoomRepository chatRoomRepo;

    @PostMapping("/open")
    public ChatRoom openRoom(HttpSession session) {

        String username = (String) session.getAttribute("username");

        ChatRoom room = new ChatRoom();
        room.setUsername(username != null ? username : "Guest-" + System.currentTimeMillis());
        room.setStatus("OPEN");

        chatRoomRepo.save(room);
        return room;
    }

}
