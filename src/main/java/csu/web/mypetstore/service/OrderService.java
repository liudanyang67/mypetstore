package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Order;
import csu.web.mypetstore.persistence.OrderDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    
    @Autowired
    private OrderDao orderDao;
    
    public void insertOrder(Order order) {
        order.generateOrderId();
        orderDao.insertOrder(order);
        orderDao.insertOrderStatus(order);
        
        // 插入订单项
        for (csu.web.mypetstore.domain.LineItem lineItem : order.getLineItems()) {
            lineItem.setOrderId(order.getOrderId());
            orderDao.insertLineItem(lineItem);
        }
    }

    public Order getOrder(int orderId) {
        return orderDao.getOrder(orderId);
    }

    public List<Order> getOrdersByUsername(String username) {
        return orderDao.getOrdersByUsername(username);
    }

    public void updateOrderStatus(Order order) {
        // 订单状态更新逻辑待实现
    }
    // OrderService.java
    public List<Order> getAllOrders() { return orderDao.getAllOrders(); }
    public void updateOrderStatus(int orderId, String status) { orderDao.updateOrderStatus(orderId, status); }
    public void deleteOrder(int orderId) {
        orderDao.deleteLineItemsByOrderId(orderId);
        orderDao.deleteOrderStatusByOrderId(orderId);
        orderDao.deleteOrder(orderId);
    }
}
