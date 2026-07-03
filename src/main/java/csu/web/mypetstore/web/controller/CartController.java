package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.service.CartService;
import csu.web.mypetstore.service.CatalogService;
import csu.web.mypetstore.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@Controller
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private CatalogService catalogService;
    
    @Autowired
    private LogService logService;
    
    @GetMapping("/cart")
    public ModelAndView cart(HttpSession session) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        
        Cart cart = (Cart) session.getAttribute("cart");
        
        if (loginAccount != null) {
            if (cart == null || cart.getUsername() == null) {
                cart = cartService.loadCartFromDatabase(loginAccount.getUsername());
            }
        } else if (cart == null) {
            cart = new Cart();
        }
        
        session.setAttribute("cart", cart);
        
        ModelAndView mav = new ModelAndView();
        mav.setViewName("cart/cart");
        mav.addObject("cart", cart);
        return mav;
    }
    
    @GetMapping("/addItemToCart")
    public String addToCart(@RequestParam(required = false) String workingItemId,
                           HttpSession session,
                           HttpServletRequest request) {
        if (workingItemId == null || workingItemId.trim().isEmpty()) {
            return "redirect:/cart";
        }
        
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        Cart cart = (Cart) session.getAttribute("cart");
        
        if (cart == null) {
            cart = new Cart();
            if (loginAccount != null) {
                cart.setUsername(loginAccount.getUsername());
            }
        }
        
        if (cart.containsItemId(workingItemId)) {
            cart.incrementQuantityByItemId(workingItemId);
        } else {
            boolean isInStock = catalogService.isItemInStock(workingItemId);
            Item item = catalogService.getItem(workingItemId);
            
            if (item != null) {
                cart.addItem(item, isInStock);
            }
        }
        
        if (loginAccount != null) {
            cartService.saveCartToDatabase(loginAccount.getUsername(), cart);
            cartService.updateCartItemState(loginAccount.getUsername(), workingItemId, "exist");
            logService.recordAction(loginAccount.getUsername(), "ADD_TO_CART", 
                "添加商品到购物车，商品ID：" + workingItemId, request);
        }
        
        session.setAttribute("cart", cart);
        
        return "redirect:/cart";
    }
    
    @PostMapping("/buyNow")
    public String buyNow(@RequestParam String workingItemId,
                        @RequestParam(defaultValue = "1") int quantity,
                        HttpSession session,
                        HttpServletRequest request) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            return "redirect:/signonForm";
        }
        
        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null) {
            cart = new Cart();
        }
        
        if (cart.containsItemId(workingItemId)) {
            cart.incrementQuantityByItemId(workingItemId);
        } else {
            boolean isInStock = catalogService.isItemInStock(workingItemId);
            Item item = catalogService.getItem(workingItemId);
            cart.addItem(item, isInStock);
        }
        
        cartService.saveCartToDatabase(loginAccount.getUsername(), cart);
        session.setAttribute("cart", cart);
        
        logService.recordAction(loginAccount.getUsername(), "BUY_NOW", 
            "立即购买商品，商品ID：" + workingItemId, request);
        
        return "redirect:/cart";
    }
    
    @PostMapping("/updateCart")
    public String updateCart(@RequestParam Map<String, String> params,
                            HttpSession session) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        Cart cart = (Cart) session.getAttribute("cart");
        
        if (cart == null) {
            return "redirect:/cart";
        }
        
        for (CartItem cartItem : cart.getCartItemList()) {
            String itemId = cartItem.getItem().getItemId();
            String quantityStr = params.get(itemId);
            
            if (quantityStr != null && !quantityStr.trim().isEmpty()) {
                try {
                    int quantity = Integer.parseInt(quantityStr);
                    cart.setQuantityByItemId(itemId, quantity);
                    
                    if (loginAccount != null) {
                        cartService.updateCartItem(loginAccount.getUsername(), itemId, quantity);
                    }
                } catch (NumberFormatException e) {
                    // 忽略无效的数量格式
                }
            }
        }
        
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }
    
    @GetMapping("/removeCart")
    public String removeFromCart(@RequestParam String workingItemId,
                                HttpSession session,
                                HttpServletRequest request) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        Cart cart = (Cart) session.getAttribute("cart");
        
        if (cart == null || workingItemId == null) {
            return "redirect:/cart";
        }
        
        Item item = cart.removeItemById(workingItemId);
        
        if (item == null) {
            return "common/error";
        }
        
        if (loginAccount != null) {
            cartService.removeCartItem(loginAccount.getUsername(), workingItemId);
            logService.recordAction(loginAccount.getUsername(), "REMOVE_FROM_CART", 
                "从购物车移除商品，商品ID：" + workingItemId, request);
        }
        
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }
    
    @PostMapping("/clearCart")
    public String clearCart(HttpSession session) {
        Account loginAccount = (Account) session.getAttribute("loginAccount");
        if (loginAccount == null) {
            return "redirect:/signonForm";
        }
        
        cartService.clearCart(loginAccount.getUsername());
        Cart newCart = new Cart();
        session.setAttribute("cart", newCart);
        
        return "redirect:/cart";
    }
}


