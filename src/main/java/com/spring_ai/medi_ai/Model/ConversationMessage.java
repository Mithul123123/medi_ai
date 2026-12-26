package com.spring_ai.medi_ai.Model;

public class ConversationMessage {

    private String role;

    private String content;

    public ConversationMessage() {}

    public ConversationMessage(String role, String content) {
        this.role = role;
        this.content = content;
    }

    public String getRole() {
        return role;
    }

    public String getContent() {
        return content;
    }
}
