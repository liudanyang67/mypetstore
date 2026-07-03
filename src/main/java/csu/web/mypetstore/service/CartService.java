package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Cart;
import csu.web.mypetstore.domain.CartItem;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.persistence.CartDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CartService {
    
    @Autowired
    private CartDao cartDao;
    
    @Autowired
    private CatalogService catalogService;
    
    public List<CartItem> getCartItemsByUsername(String username) {
        return cartDao.getCartItemsByUsername(username);
    }
    
    public void addToCart(String username, String itemId, int quantity) {
        int existingQuantity = getQuantityByUsernameAndItemId(username, itemId);
        if (existingQuantity > 0) {
            cartDao.updateCartItem(username, itemId, existingQuantity + quantity);
        } else {
            cartDao.insertCartItem(username, itemId, quantity);
        }
    }
    
    public void updateCartItem(String username, String itemId, int quantity) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(username, itemId);
        } else {
            cartDao.updateCartItem(username, itemId, quantity);
        }
    }
    
    public void removeCartItem(String username, String itemId) {
        cartDao.deleteCartItem(username, itemId);
    }
    
    public void clearCart(String username) {
        cartDao.clearCartByUsername(username);
    }
    
    public int getQuantityByUsernameAndItemId(String username, String itemId) {
        Integer quantity = cartDao.getQuantityByUsernameAndItemId(username, itemId);
        return quantity != null ? quantity : 0;
    }
    
    public void updateCartItemState(String username, String itemId, String state) {
        cartDao.updateCartItemState(username, itemId, state);
    }
    
    public Cart loadCartFromDatabase(String username) {
        Cart cart = new Cart(username);
        List<CartItem> cartItems = cartDao.getCartItemsByUsername(username);
        
        for (CartItem cartItem : cartItems) {
            Item item = catalogService.getItem(cartItem.getItem().getItemId());
            if (item != null) {
                CartItem newCartItem = new CartItem();
                newCartItem.setItem(item);
                newCartItem.setQuantity(cartItem.getQuantity());
                newCartItem.setInStock(catalogService.isItemInStock(item.getItemId()));
                cart.addItem(newCartItem.getItem(), newCartItem.isInStock());
                cart.setQuantityByItemId(item.getItemId(), cartItem.getQuantity());
            }
        }
        
        return cart;
    }
    
    public void saveCartToDatabase(String username, Cart cart) {
        cartDao.clearCartByUsername(username);
        
        for (CartItem cartItem : cart.getCartItemList()) {
            if (cartItem.getQuantity() > 0) {
                cartDao.insertCartItem(username, cartItem.getItem().getItemId(), cartItem.getQuantity());
            }
        }
    }
}
