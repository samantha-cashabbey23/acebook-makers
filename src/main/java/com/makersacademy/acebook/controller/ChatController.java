package com.makersacademy.acebook.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Autowired;

import com.makersacademy.acebook.model.ChatMessage;
import com.makersacademy.acebook.repository.ChatMessageRepository;

@Controller
public class ChatController {
    @Autowired
    private ChatMessageRepository repository;

    @GetMapping("/chats")
    public String index() {
        return "/chats/index";
    }

    @GetMapping("/chats/messages/{chatId}")
    public String chatById(Model model, @PathVariable Long chatId) {
        Iterable<ChatMessage> messages = repository.getChatMessagesByChatId(chatId);
        model.addAttribute("messages", messages);
        return "/chats/by_id";
    }
 
    // On client, send messages to 
    // {Application Destination Prefix}/{path below}
    @MessageMapping("/send")
    // On client, recieve messages from
    // {path below}
    // Note that path starts with simple broker path from web socket config
    @SendTo("/chats/broker/new-messages")
    public ChatMessage processMessage(ChatMessage msg) {
        repository.save(msg);
        return msg;
    }
}
