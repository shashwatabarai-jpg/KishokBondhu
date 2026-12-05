package com.krishokbondhu.service;

import com.krishokbondhu.model.ChatMessage;
import com.krishokbondhu.model.Listing;
import com.krishokbondhu.model.User;
import com.krishokbondhu.repository.ChatMessageRepository;
import com.krishokbondhu.repository.ListingRepository;
import com.krishokbondhu.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * একটি কথোপকথন = একটি বিজ্ঞাপন + একজন ক্রেতা। বিক্রেতা হলো বিজ্ঞাপনের মালিক।
 * শুধু এই দুজনই বার্তা দেখতে ও পাঠাতে পারে।
 */
@Service
@Transactional
public class ChatService {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public record ThreadInfo(Long listingId, String buyerPhone, String sellerPhone,
                             String otherName, String otherPhone, String title) { }

    public record MessageView(Long id, String body, boolean mine, String time) { }

    public record ConversationView(Long listingId, String buyerPhone, String otherName,
                                   String title, String lastBody, String lastTime) { }

    private final ChatMessageRepository messages;
    private final ListingRepository listings;
    private final UserRepository users;

    public ChatService(ChatMessageRepository messages, ListingRepository listings, UserRepository users) {
        this.messages = messages;
        this.listings = listings;
        this.users = users;
    }

    /** me এই কথোপকথনের অংশ না হলে বা কিছু ঠিক না থাকলে null। */
    @Transactional(readOnly = true)
    public ThreadInfo thread(String me, Long listingId, String buyerPhone) {
        boolean buyerOk = users.findByPhone(buyerPhone).filter(u -> !u.isFarmer()).isPresent();
        if (!buyerOk) {
            return null;
        }
        Listing listing = listings.findById(listingId).orElse(null);
        ChatMessage last = messages.findFirstByListingIdAndBuyerPhoneOrderByIdDesc(listingId, buyerPhone).orElse(null);

        String sellerPhone;
        String title;
        if (listing != null) {
            sellerPhone = listing.getPhone();
            title = listing.getTitle();
        } else if (last != null) {
            sellerPhone = last.getSellerPhone();   // বিজ্ঞাপন মুছে গেলেও পুরোনো কথোপকথন খোলা যায়
            title = last.getListingTitle();
        } else {
            return null;
        }
        if (!me.equals(buyerPhone) && !me.equals(sellerPhone)) {
            return null;
        }
        if (me.equals(buyerPhone) && me.equals(sellerPhone)) {
            return null;
        }
        // কথা শুরু করতে পারে শুধু ক্রেতা; বিক্রেতা অন্য কোনো ক্রেতার নম্বরে নিজে থেকে বার্তা পাঠাতে পারে না
        if (last == null && !me.equals(buyerPhone)) {
            return null;
        }
        String otherPhone = me.equals(buyerPhone) ? sellerPhone : buyerPhone;
        String otherName = users.findByPhone(otherPhone).map(User::getName).orElse(otherPhone);
        return new ThreadInfo(listingId, buyerPhone, sellerPhone, otherName, otherPhone, title);
    }

    @Transactional(readOnly = true)
    public List<MessageView> messages(String me, Long listingId, String buyerPhone) {
        List<MessageView> out = new ArrayList<>();
        for (ChatMessage m : messages.findByListingIdAndBuyerPhoneOrderByIdAsc(listingId, buyerPhone)) {
            out.add(new MessageView(m.getId(), m.getBody(), me.equals(m.getSenderPhone()),
                    m.getCreatedAt().format(TIME)));
        }
        return out;
    }

    /** সফল হলে true। */
    public boolean send(String me, Long listingId, String buyerPhone, String text) {
        String body = text == null ? "" : text.trim();
        if (body.isEmpty() || body.length() > 1000) {
            return false;
        }
        ThreadInfo t = thread(me, listingId, buyerPhone);
        if (t == null) {
            return false;
        }
        messages.save(new ChatMessage(listingId, t.title(), t.sellerPhone(), buyerPhone, me, body));
        return true;
    }

    /** আমার সব কথোপকথন, নতুনটা আগে। */
    @Transactional(readOnly = true)
    public List<ConversationView> inbox(String me) {
        Map<String, ChatMessage> latest = new LinkedHashMap<>();
        for (ChatMessage m : messages.findBySellerPhoneOrBuyerPhoneOrderByIdDesc(me, me)) {
            latest.putIfAbsent(m.getListingId() + "|" + m.getBuyerPhone(), m);   // প্রথমটাই সবচেয়ে নতুন
        }
        List<ConversationView> out = new ArrayList<>();
        for (ChatMessage m : latest.values()) {
            String otherPhone = me.equals(m.getBuyerPhone()) ? m.getSellerPhone() : m.getBuyerPhone();
            String name = users.findByPhone(otherPhone).map(User::getName).orElse(otherPhone);
            LocalDateTime at = m.getCreatedAt();
            out.add(new ConversationView(m.getListingId(), m.getBuyerPhone(), name,
                    m.getListingTitle(), m.getBody(), at.format(TIME)));
        }
        return out;
    }
}
