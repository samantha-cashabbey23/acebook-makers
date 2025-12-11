package com.makersacademy.acebook.controller;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.view.RedirectView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import com.makersacademy.acebook.model.ChatMessage;
import com.makersacademy.acebook.model.Chat;
import com.makersacademy.acebook.model.User;
import com.makersacademy.acebook.repository.ChatRepository;
import com.makersacademy.acebook.repository.ChatMessageRepository;
import com.makersacademy.acebook.repository.UserRepository;


@Controller
public class ChatController {
    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    // TODO: replace with friends repository
    @Autowired
    private UserRepository userRepository;

    // TODO: Change this to only show chats with friends
    @GetMapping("/chats")
    public String index(Model model) {
        Iterable<User> allUsers = userRepository.findAll();
        model.addAttribute("allUsers", allUsers);
        return "/chats/index";
    }
    
    @GetMapping("/chats/messages/dm/{userId}")
    public RedirectView chatByUserFullname(@PathVariable Long userId, @AuthenticationPrincipal OAuth2User principal) {
        try {
            Long chatId = chatRepository.findChatOfDM(principal.getAttribute("id"), userId).getId();
            return new RedirectView("/chats/messages/" + chatId.toString());
        } catch(Exception error) {
            Chat chat = new Chat(principal.getAttribute("id"), userId);
            chatRepository.save(chat);
            System.out.println(chat);
            return new RedirectView("/chats/messages/" + chat.getId().toString());
        }
    }

    @GetMapping("/chats/messages/{chatId}")
    public String chatById(Model model, @PathVariable Long chatId, @AuthenticationPrincipal OAuth2User principal) {
        Iterable<ChatMessage> messages = chatMessageRepository.findChatMessagesByChatIdOrderBySentAtAsc(chatId);
        model.addAttribute("messages", messages);
        model.addAttribute("principal", principal);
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
        chatMessageRepository.save(msg);
        return msg;
    }
}
