package csu.web.mypetstore.persistence;

import csu.web.mypetstore.domain.Item;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface ItemDao {

    void updateInventoryQuantity(Map<String, Object> param);

    Integer getInventoryQuantity(@Param("itemId") String itemId);

    List<Item> getItemListByProduct(@Param("productId") String productId);

    Item getItem(@Param("itemId") String itemId);

    void insertItem(Item item);
    void updateItem(Item item);
    void deleteItem(String itemId);
    List<Item> getAllItems();
    void updateItemStatus(String itemId, String status); // 上架/下架
    void deleteInventory(String itemId); // 删除 Item 时一并删除库存
    void updateInventoryQuantityDirect(@Param("itemId") String itemId, @Param("quantity") int quantity);


}
