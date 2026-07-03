package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ProductDao {
    List<Product> getProductListByCategory(@Param("categoryId") String categoryId);

    Product getProduct(@Param("productId") String productId);
    void insertProduct(Product product);
    void updateProduct(Product product);
    void deleteProduct(String productId);
    List<Product> getAllProducts();  // 用于后台列表
    List<Product> searchProductList(@Param("keywords") String keywords);

}
