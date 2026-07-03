// AdminProductController.java
package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Category;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/admin/product")
public class AdminProductController {

    @Autowired
    private CatalogService catalogService;

    // 商品分类管理
    @GetMapping("/categoryList")
    public String categoryList(Model model) {
        model.addAttribute("categoryList", catalogService.getCategoryList());
        return "admin/categoryList";
    }

    @GetMapping("/addCategory")
    public String addCategoryForm(Model model) {
        model.addAttribute("category", new Category());
        return "admin/addCategory";
    }

    @PostMapping("/addCategory")
    public String addCategory(Category category) {
        catalogService.addCategory(category);
        return "redirect:/admin/product/categoryList";
    }

    @GetMapping("/editCategory")
    public String editCategoryForm(@RequestParam String categoryId, Model model) {
        model.addAttribute("category", catalogService.getCategory(categoryId));
        return "admin/editCategory";
    }

    @PostMapping("/updateCategory")
    public String updateCategory(Category category) {
        catalogService.updateCategory(category);
        return "redirect:/admin/product/categoryList";
    }

    @GetMapping("/deleteCategory")
    public String deleteCategory(@RequestParam String categoryId) {
        List<Product> products = catalogService.getProductListByCategory(categoryId);
        if (products != null && !products.isEmpty()) {
            // 可以添加错误消息到 model，重定向回列表页并显示错误
            return "redirect:/admin/product/categoryList?error=hasChildren";
        }
        catalogService.deleteCategory(categoryId);
        return "redirect:/admin/product/categoryList";
    }

// 在 AdminProductController 类中添加 ==========

    // Product 列表
    @GetMapping("/productList")
    public String productList(Model model) {
        model.addAttribute("products", catalogService.getAllProducts());
        return "admin/productList";
    }

    // 新增 Product 表单
    @GetMapping("/addProduct")
    public String addProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", catalogService.getCategoryList());
        return "admin/addProduct";
    }

    // 新增 Product 提交
    @PostMapping("/addProduct")
    public String addProduct(Product product) {
        catalogService.addProduct(product);
        return "redirect:/admin/product/productList";
    }

    // 编辑 Product 表单
    @GetMapping("/editProduct")
    public String editProductForm(@RequestParam  String productId, Model model) {
        model.addAttribute("product", catalogService.getProduct(productId));
        model.addAttribute("categories", catalogService.getCategoryList());
        return "admin/editProduct";
    }

    // 更新 Product 提交
    @PostMapping("/updateProduct")
    public String updateProduct(Product product) {
        catalogService.updateProduct(product);
        return "redirect:/admin/product/productList";
    }

    // 删除 Product
    @GetMapping("/deleteProduct")
    public String deleteProduct(@RequestParam  String productId) {
        catalogService.deleteProduct(productId);
        return "redirect:/admin/product/productList";
    }

    // Item 列表
    @GetMapping("/itemList")
    public String itemList(Model model) {
        model.addAttribute("items", catalogService.getAllItems());
        return "admin/itemList";
    }

    // 新增 Item 表单
    @GetMapping("/addItem")
    public String addItemForm(Model model) {
        model.addAttribute("item", new Item());
        model.addAttribute("products", catalogService.getAllProducts()); // 需要先实现 getAllProducts
        return "admin/addItem";
    }

    // 新增 Item 提交
    @PostMapping("/addItem")
    public String addItem(Item item) {
        catalogService.addItem(item);
        // 同时初始化库存（INVENTORY 表）
        catalogService.updateItemInventory(item.getItemId(), item.getQuantity());
        return "redirect:/admin/product/itemList";
    }

    // 编辑 Item 表单
    @GetMapping("/editItem")
    public String editItemForm(@RequestParam  String itemId, Model model) {
        model.addAttribute("item", catalogService.getItem(itemId));
        model.addAttribute("products", catalogService.getAllProducts());
        return "admin/editItem";
    }

    // 更新 Item 提交
    @PostMapping("/updateItem")
    public String updateItem(Item item) {
        catalogService.updateItem(item);
        return "redirect:/admin/product/itemList";
    }

    // 删除 Item
    @GetMapping("/deleteItem")
    public String deleteItem(@RequestParam  String itemId) {
        catalogService.deleteItem(itemId);
        return "redirect:/admin/product/itemList";
    }

    // 上下架商品
    @GetMapping("/toggleItemStatus")
    public String toggleItemStatus(@RequestParam String itemId, @RequestParam String currentStatus) {
        String newStatus = "P".equals(currentStatus) ? "N" : "P";
        catalogService.updateItemStatus(itemId, newStatus);
        return "redirect:/admin/product/itemList";
    }

    // 单独修改库存
    @PostMapping("/updateInventory")
    public String updateInventory(@RequestParam String itemId, @RequestParam int quantity) {
        catalogService.updateItemInventory(itemId, quantity);
        return "redirect:/admin/product/itemList";
    }

}
