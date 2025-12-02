package com.haui.controller.chat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import com.haui.dto.ChatPayload;
import com.haui.model.ChatMessage;
import com.haui.model.ChatRoom;
import com.haui.repository.ChatMessageRepository;
import com.haui.repository.ChatRoomRepository;

import jakarta.servlet.http.HttpSession;

@Controller
public class ChatWSController {
    @Autowired
    private SimpMessagingTemplate messaging;

    @Autowired
    private ChatRoomRepository roomRepo;

    @Autowired
    private ChatMessageRepository messageRepo;

    @MessageMapping("/send")
    public void send(ChatPayload payload) {

        ChatRoom room = roomRepo.findById(payload.getRoomId()).orElseThrow();

        ChatMessage chatMsg = new ChatMessage();
        chatMsg.setRoom(room);
        chatMsg.setSender(payload.getSender());
        chatMsg.setMessage(payload.getMessage());
        messageRepo.save(chatMsg);

        messaging.convertAndSend("/topic/room/" + payload.getRoomId(), payload);
    }

}
