package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.LineItem;
import csu.web.mypetstore.domain.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface OrderDao {

    List<Order> getOrdersByUsername(@Param("username") String username);

    Order getOrder(@Param("orderId") int orderId);

    void insertOrder(Order order);

    void insertOrderStatus(Order order);

    void insertLineItem(LineItem lineItem);
    // OrderDao.java
    List<Order> getAllOrders();
    void updateOrderStatus(@Param("orderId") int orderId, @Param("status") String status);
    void deleteOrder(@Param("orderId") int orderId);
    void deleteLineItemsByOrderId(@Param("orderId") int orderId);
    void deleteOrderStatusByOrderId(@Param("orderId") int orderId);
}
