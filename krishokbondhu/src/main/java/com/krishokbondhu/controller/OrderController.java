package com.krishokbondhu.controller;

import com.krishokbondhu.model.MarketOrder;
import com.krishokbondhu.model.OrderStatus;
import com.krishokbondhu.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;
import java.util.function.BiConsumer;

@Controller
public class OrderController {
    private final OrderService orders;

    public OrderController(OrderService orders) {
        this.orders = orders;
    }

    @GetMapping("/orders")
    public String list(Model model, Principal principal) {
        List<MarketOrder> list = orders.ordersFor(principal.getName());
        List<MarketOrder> done = list.stream().filter(o -> o.getStatus() == OrderStatus.COMPLETED).toList();
        model.addAttribute("orders", list);
        model.addAttribute("doneTotal", done.stream().mapToDouble(MarketOrder::getTotalAmount).sum());
        model.addAttribute("doneFees", done.stream().mapToDouble(MarketOrder::getCommissionAmount).sum());
        model.addAttribute("doneNet", done.stream().mapToDouble(MarketOrder::getSellerAmount).sum());
        model.addAttribute("commissionRate", orders.getCommissionRate());
        return "orders";
    }

    @PostMapping("/orders")
    public String place(@RequestParam Long listingId, @RequestParam double quantity,
                        Principal principal, RedirectAttributes ra) {
        try {
            orders.place(principal.getName(), listingId, quantity);
            ra.addFlashAttribute("flashOk", "order.ok.placed");
            return "redirect:/orders";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("flashError", e.getMessage());
            return "redirect:/market";
        }
    }

    @PostMapping("/orders/{id}/accept")
    public String accept(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        return act(orders::accept, p, id, ra, "order.ok.accepted");
    }

    @PostMapping("/orders/{id}/reject")
    public String reject(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        return act(orders::reject, p, id, ra, "order.ok.rejected");
    }

    @PostMapping("/orders/{id}/complete")
    public String complete(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        return act(orders::complete, p, id, ra, "order.ok.completed");
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable Long id, Principal p, RedirectAttributes ra) {
        return act(orders::cancel, p, id, ra, "order.ok.cancelled");
    }

    private String act(BiConsumer<String, Long> action, Principal p, Long id,
                       RedirectAttributes ra, String okKey) {
        try {
            action.accept(p.getName(), id);
            ra.addFlashAttribute("flashOk", okKey);
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("flashError", e.getMessage());
        }
        return "redirect:/orders";
    }
}
