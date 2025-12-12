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
import com.makersacademy.acebook.service.FriendshipService;
import java.util.Optional;


@Controller
public class ChatController {
    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private ChatMessageRepository chatMessageRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FriendshipService friendshipService;

    @GetMapping("/chats")
    public String index(Model model, @AuthenticationPrincipal OAuth2User principal) {
        String currentUserAuth0Id = principal.getAttribute("sub");
        User current = userRepository.findUserByAuth0Id(currentUserAuth0Id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid user auth0 id"));
        Iterable<User> friends = friendshipService.getFriendsForUser(current.getId());
        model.addAttribute("friends", friends);
        return "/chats/index";
    }
    
    @GetMapping("/chats/messages/dm/{userId}")
    public RedirectView chatByUserFullname(@PathVariable Long userId, @AuthenticationPrincipal OAuth2User principal) {
        String currentUserAuth0Id = principal.getAttribute("sub");
        User current = userRepository.findUserByAuth0Id(currentUserAuth0Id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid user auth0 id"));
        Long currentId = current.getId();
        Long member1Id = userId < currentId ? userId : currentId;
        Long member2Id = userId < currentId ? currentId : userId;
        Optional<Chat> chat = chatRepository.findChatOfDM(member1Id, member2Id);
        if(chat.isPresent()) {
            return new RedirectView("/chats/messages/" + chat.get().getId().toString());
        } else {
            Chat newChat = new Chat(member1Id, member2Id);
            chatRepository.save(newChat);
            return new RedirectView("/chats/messages/" + newChat.getId().toString());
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
