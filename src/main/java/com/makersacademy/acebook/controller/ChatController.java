package com.makersacademy.acebook.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import com.makersacademy.acebook.model.ChatMessage;


@Controller
public class ChatController {
    @GetMapping("/chats/1")
    public String index(Model model) {
        return "/chats/index";
    }
    
    // On client, send messages to 
    // {Application Destination Prefix}/{path below}
    @MessageMapping("/send")
    // On client, recieve messages from
    // {path below}
    // Note that path starts with simple broker path from web socket config
    @SendTo("/chats/broker/new-messages")
    public ChatMessage processMessage(ChatMessage msg) {
        return msg;
    }
}
