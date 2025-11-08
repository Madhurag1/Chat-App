package com.chat.app.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {
    private long id;
    private String sender;
    private String content;
	public String getSender() {
		// TODO Auto-generated method stub
		return sender;
	}
	public String getContent() {
		// TODO Auto-generated method stub
		return content;
	}
	
}
