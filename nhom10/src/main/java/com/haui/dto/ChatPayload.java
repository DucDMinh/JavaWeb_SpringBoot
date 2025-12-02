package com.haui.dto;

import lombok.Data;

@Data
public class ChatPayload {
    private Long roomId;
    private String sender;
    private String message;
}
