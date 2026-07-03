package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

// AdminOrderController.java
@Controller
@RequestMapping("/admin/order")
public class AdminOrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/list")
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getAllOrders());
        return "admin/orderList";
    }

    @GetMapping("/view")
    public String viewOrder(@RequestParam int orderId, Model model) {
        model.addAttribute("order", orderService.getOrder(orderId));
        return "admin/orderView";
    }

    @PostMapping("/updateStatus")
    public String updateStatus(@RequestParam int orderId, @RequestParam String status) {
        orderService.updateOrderStatus(orderId, status);
        return "redirect:/admin/order/list";
    }

    @GetMapping("/ship")
    public String shipOrder(@RequestParam int orderId) {
        orderService.updateOrderStatus(orderId, "S");
        return "redirect:/admin/order/list";
    }

    @GetMapping("/delete/{orderId}")
    public String deleteOrder(@PathVariable int orderId) {
        orderService.deleteOrder(orderId);
        return "redirect:/admin/order/list";
    }
}