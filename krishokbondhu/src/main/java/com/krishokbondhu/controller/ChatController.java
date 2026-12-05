package com.krishokbondhu.controller;

import com.krishokbondhu.service.ChatService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.security.Principal;
import java.util.List;

@Controller
public class ChatController {
    private final ChatService chat;

    public ChatController(ChatService chat) {
        this.chat = chat;
    }

    /** আমার সব কথোপকথন। */
    @GetMapping("/chat")
    public String inbox(Model model, Principal principal) {
        model.addAttribute("conversations", chat.inbox(principal.getName()));
        return "chat-inbox";
    }

    @GetMapping("/chat/{listingId}/{buyerPhone}")
    public String thread(@PathVariable Long listingId, @PathVariable String buyerPhone,
                         Model model, Principal principal) {
        var info = chat.thread(principal.getName(), listingId, buyerPhone);
        if (info == null) {
            return "redirect:/chat";
        }
        model.addAttribute("info", info);
        model.addAttribute("chatMessages", chat.messages(principal.getName(), listingId, buyerPhone));
        return "chat";
    }

    /** পেজ খোলা থাকলে JS প্রতি কয়েক সেকেন্ডে এটা থেকে নতুন বার্তা আনে। */
    @GetMapping("/chat/{listingId}/{buyerPhone}/messages")
    @ResponseBody
    public List<ChatService.MessageView> messages(@PathVariable Long listingId, @PathVariable String buyerPhone,
                                                  Principal principal) {
        if (chat.thread(principal.getName(), listingId, buyerPhone) == null) {
            return List.of();
        }
        return chat.messages(principal.getName(), listingId, buyerPhone);
    }

    @PostMapping("/chat/{listingId}/{buyerPhone}")
    public String send(@PathVariable Long listingId, @PathVariable String buyerPhone,
                       @RequestParam String text, Principal principal) {
        chat.send(principal.getName(), listingId, buyerPhone, text);
        return "redirect:/chat/" + listingId + "/" + buyerPhone;
    }
}
