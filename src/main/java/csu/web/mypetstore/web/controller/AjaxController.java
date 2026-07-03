package csu.web.mypetstore.web.controller;

import com.alibaba.fastjson.JSON;
import csu.web.mypetstore.domain.Account;
import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.AccountService;
import csu.web.mypetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AjaxController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private CatalogService catalogService;

    @GetMapping("/checkAccount")
    @ResponseBody
    public Map<String, Object> checkAccount(@RequestParam String username) {
        Map<String, Object> result = new HashMap<>();
        boolean exist = false;
        if (username != null && !username.trim().isEmpty()) {
            exist = accountService.getAccountByUsername(username.trim()) != null;
        }
        result.put("exist", exist);
        return result;
    }

    @GetMapping("/productAuto")
    @ResponseBody
    public List<Map<String, Object>> productAutoComplete(@RequestParam String keyword) {
        List<Product> productList = catalogService.searchProductList(keyword);

        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Product product : productList) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", product.getProductId());
            map.put("label", product.getName());
            map.put("value", product.getName());
            result.add(map);
        }
        return result;
    }

    @GetMapping("/productInfo")
    @ResponseBody
    public List<Product> productInfo(@RequestParam String categoryId) {
        return catalogService.getProductListByCategory(categoryId);
    }

    @PostMapping("/updateCartAjax")
    @ResponseBody
    public Map<String, Object> updateCartAjax(@RequestParam String itemId,
                                              @RequestParam String quantity,
                                              HttpSession session) {
        Map<String, Object> result = new HashMap<>();

        Cart cart = (Cart) session.getAttribute("cart");
        if (cart == null || itemId == null || quantity == null) {
            result.put("ok", false);
            return result;
        }

        try {
            int qty = Integer.parseInt(quantity);
            if (qty < 1) {
                cart.removeItemById(itemId);
            } else {
                cart.setQuantityByItemId(itemId, qty);
            }

            CartItem target = null;
            for (CartItem it : cart.getCartItemList()) {
                if (itemId.equals(it.getItem().getItemId())) {
                    target = it;
                    break;
                }
            }

            BigDecimal subTotal = cart.getSubTotal();
            BigDecimal totalPrice = target == null ? BigDecimal.ZERO : target.getTotal();

            result.put("ok", true);
            result.put("subTotal", subTotal.toString());
            result.put("totalPrice", totalPrice.toString());
        } catch (Exception e) {
            result.put("ok", false);
        }

        return result;
    }
}

