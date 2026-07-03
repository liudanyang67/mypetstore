package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CartDao {
    List<CartItem> getCartItemsByUsername(@Param("username") String username);
    
    void insertCartItem(@Param("username") String username, @Param("itemId") String itemId, @Param("quantity") int quantity);
    
    void updateCartItem(@Param("username") String username, @Param("itemId") String itemId, @Param("quantity") int quantity);
    
    void deleteCartItem(@Param("username") String username, @Param("itemId") String itemId);
    
    void clearCartByUsername(@Param("username") String username);
    
    Integer getQuantityByUsernameAndItemId(@Param("username") String username, @Param("itemId") String itemId);
    
    void updateCartItemState(@Param("username") String username, @Param("itemId") String itemId, @Param("state") String state);
}
