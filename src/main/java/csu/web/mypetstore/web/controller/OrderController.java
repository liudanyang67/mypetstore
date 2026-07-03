package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.service.CartService;
import csu.web.mypetstore.service.LogService;
import csu.web.mypetstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@Controller
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartService cartService;

    @Autowired
    private LogService logService;

    @GetMapping("/newOrderForm")
    public String newOrderForm(HttpSession session, Model model) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        
        if (loginAccount == null) {
            session.setAttribute("redirectAfterLogin", "/newOrderForm");
            return "redirect:/signonForm";
        }

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.getNumberOfItems() == 0) {
            model.addAttribute("errorMsg", "购物车为空，无法下单");
            return "common/error";
        }

        // 创建订单对象并预填用户信息
        Order order = new Order();
        order.setBillToFirstName(loginAccount.getFirstName());
        order.setBillToLastName(loginAccount.getLastName());
        order.setBillAddress1(loginAccount.getAddress1());
        order.setBillAddress2(loginAccount.getAddress2());
        order.setBillCity(loginAccount.getCity());
        order.setBillState(loginAccount.getState());
        order.setBillZip(loginAccount.getZip());
        order.setBillCountry(loginAccount.getCountry());
        
        model.addAttribute("order", order);
        return "order/newOrder";
    }

    @PostMapping("/newOrder")
    public String newOrder(@RequestParam Map<String, String> params,
                           HttpSession session,
                           Model model,
                           HttpServletRequest request) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            return "redirect:/signonForm";
        }

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || cart.getNumberOfItems() == 0) {
            model.addAttribute("errorMsg", "购物车为空，无法下单");
            return "common/error";
        }

        Order order = new Order();
        order.initOrder(loginAccount, cart);

        // 设置支付信息
        order.setCardType("Visa");
        order.setCreditCard(params.get("order.creditCard"));
        order.setExpiryDate(params.get("order.expiryDate"));
        
        // 设置账单地址
        order.setBillToFirstName(params.get("order.billToFirstName"));
        order.setBillToLastName(params.get("order.billToLastName"));
        order.setBillAddress1(params.get("order.billAddress1"));
        order.setBillAddress2(params.get("order.billAddress2"));
        order.setBillCity(params.get("order.billCity"));
        order.setBillState(params.get("order.billState"));
        order.setBillZip(params.get("order.billZip"));
        order.setBillCountry(params.get("order.billCountry"));
        
        // 检查是否需要不同的收货地址
        String shippingAddressRequired = params.get("shippingAddressRequired");
        if ("on".equals(shippingAddressRequired)) {
            // 如果用户要求不同的收货地址，从表单获取（需要前端添加收货地址字段）
            // 目前先使用账户信息中的地址（已在initOrder中设置）
        }
        // 否则使用initOrder中从账户信息设置的收货地址

        orderService.insertOrder(order);

        logService.recordAction(loginAccount.getUsername(), "CREATE_ORDER",
                "创建订单，订单ID：" + order.getOrderId(), request);

        List<CartItem> cartItems = cart.getCartItemList();
        for (CartItem cartItem : cartItems) {
            cartService.updateCartItemState(loginAccount.getUsername(),
                    cartItem.getItem().getItemId(), "bought");
        }

        session.removeAttribute("tempCart");
        session.removeAttribute("cart");

        return "redirect:/viewOrder?orderId=" + order.getOrderId();
    }

    @GetMapping("/viewOrder")
    public String viewOrder(@RequestParam int orderId,
                            HttpSession session,
                            Model model) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            return "redirect:/signonForm";
        }

        Order order = orderService.getOrder(orderId);
        if (order == null) {
            model.addAttribute("errorMsg", "订单不存在");
            return "common/error";
        }

        if (!order.getUsername().equals(loginAccount.getUsername())) {
            model.addAttribute("errorMsg", "您无权查看此订单");
            return "common/error";
        }

        model.addAttribute("order", order);
        return "order/viewOrder";
    }

    @GetMapping("/listOrders")
    public String listOrders(HttpSession session, Model model) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            return "redirect:/signonForm";
        }

        List<Order> orders = orderService.getOrdersByUsername(loginAccount.getUsername());
        model.addAttribute("orders", orders);
        return "order/listOrders";
    }
}

