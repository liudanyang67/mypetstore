package csu.web.mypetstore.service;

import csu.web.mypetstore.domain.Category;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.persistence.CategoryDao;
import csu.web.mypetstore.persistence.ItemDao;
import csu.web.mypetstore.persistence.ProductDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CatalogService {
    
    @Autowired
    private CategoryDao categoryDao;
    
    @Autowired
    private ProductDao productDao;
    
    @Autowired
    private ItemDao itemDao;

    public List<Category> getCategoryList() {
        return categoryDao.getCategoryList();
    }

    public Category getCategory(String categoryId) {
        return categoryDao.getCategory(categoryId);
    }

    public Product getProduct(String productId) {
        return productDao.getProduct(productId);
    }

    public List<Product> getProductListByCategory(String categoryId) {
        return productDao.getProductListByCategory(categoryId);
    }

    public List<Product> searchProductList(String keyword) {
        return productDao.searchProductList("%" + keyword.toLowerCase() + "%");
    }

    public List<Item> getItemListByProduct(String productId) {
        return itemDao.getItemListByProduct(productId);
    }

    public Item getItem(String itemId) {
        return itemDao.getItem(itemId);
    }

    public boolean isItemInStock(String itemId) {
        Integer quantity = itemDao.getInventoryQuantity(itemId);
        return quantity != null && quantity > 0;
    }
    
    public void updateInventoryQuantity(String itemId, int increment) {
        java.util.HashMap<String, Object> param = new java.util.HashMap<>();
        param.put("itemId", itemId);
        param.put("increment", increment);
        itemDao.updateInventoryQuantity(param);
    }

    // CatalogService.java
    public void addCategory(Category category) { categoryDao.insertCategory(category); }
    public void updateCategory(Category category) { categoryDao.updateCategory(category); }
    public void deleteCategory(String categoryId) {
        List<Product> products = productDao.getProductListByCategory(categoryId);
        for (Product product : products) {
            deleteProduct(product.getProductId());
        }
        categoryDao.deleteCategory(categoryId);
    }
    public List<Product> getAllProducts() {
        return productDao.getAllProducts();
    }

    public void addProduct(Product product) {
        productDao.insertProduct(product);
    }

    public void updateProduct(Product product) {
        productDao.updateProduct(product);
    }

    public void deleteProduct(String productId) {
        List<Item> items = itemDao.getItemListByProduct(productId);
        for (Item item : items) {
            deleteItem(item.getItemId());
        }
        productDao.deleteProduct(productId);
    }
    public List<Item> getAllItems() {
        return itemDao.getAllItems();
    }

    public void addItem(Item item) {
        itemDao.insertItem(item);
    }

    public void updateItem(Item item) {
        itemDao.updateItem(item);
    }

    public void deleteItem(String itemId) {
        // 先删除库存记录
        itemDao.deleteInventory(itemId);  // 需新增该方法
        itemDao.deleteItem(itemId);
    }

    public void updateItemStatus(String itemId, String status) {
        itemDao.updateItemStatus(itemId, status);
    }

    // 直接设置库存数量
    public void updateItemInventory(String itemId, int quantity) {
        itemDao.updateInventoryQuantityDirect(itemId, quantity);
    }
}
