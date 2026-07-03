package csu.web.mypetstore.web.controller;

import csu.web.mypetstore.domain.Category;
import csu.web.mypetstore.domain.Item;
import csu.web.mypetstore.domain.Product;
import csu.web.mypetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class CatalogController {
    
    @Autowired
    private CatalogService catalogService;
    
    @GetMapping("/categoryForm")
    public ModelAndView categoryForm(@RequestParam String categoryId) {
        ModelAndView mav = new ModelAndView();
        Category category = catalogService.getCategory(categoryId);
        List<Product> productList = catalogService.getProductListByCategory(categoryId);
        mav.setViewName("catalog/category");
        mav.addObject("category", category);
        mav.addObject("productList", productList);
        return mav;
    }
    
    @GetMapping("/productForm")
    public ModelAndView productForm(@RequestParam String productId) {
        ModelAndView mav = new ModelAndView();
        Product product = catalogService.getProduct(productId);
        List<Item> itemList = catalogService.getItemListByProduct(productId);
        mav.setViewName("catalog/product");
        mav.addObject("product", product);
        mav.addObject("itemList", itemList);
        return mav;
    }
    
    @GetMapping("/itemForm")
    public ModelAndView itemForm(@RequestParam String itemId) {
        ModelAndView mav = new ModelAndView();
        Item item = catalogService.getItem(itemId);
        
        if (item == null) {
            mav.setViewName("common/error");
            mav.addObject("message", "商品不存在");
            return mav;
        }
        
        mav.setViewName("catalog/item");
        mav.addObject("item", item);
        return mav;
    }
    
    @GetMapping("/searchProduct")
    public ModelAndView searchProduct(@RequestParam(required = false) String keyword) {
        ModelAndView mav = new ModelAndView();
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Product> productList = catalogService.searchProductList(keyword);
            mav.addObject("productList", productList);
            mav.addObject("keyword", keyword);
        }
        mav.setViewName("catalog/searchProduct");
        return mav;
    }
    
    @GetMapping("/productAutoComplete")
    @ResponseBody
    public List<Map<String, Object>> productAutoComplete(@RequestParam String term) {
        List<Product> products = catalogService.searchProductList(term);
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (Product product : products) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", product.getProductId());
            map.put("label", product.getName());
            map.put("value", product.getName());
            result.add(map);
        }
        return result;
    }
    
    @GetMapping("/getProductDetail")
    @ResponseBody
    public Map<String, Object> getProductDetail(@RequestParam String productId) {
        Product product = catalogService.getProduct(productId);
        Map<String, Object> result = new HashMap<>();
        if (product != null) {
            result.put("productId", product.getProductId());
            result.put("name", product.getName());
            result.put("description", product.getDescription());
            result.put("categoryId", product.getCategoryId());
        }
        return result;
    }
}

