package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Product extends BaseEntity {
    @JSONField(name = "productName")
    private String ProductName;

    @JSONField(name = "price")
    private double Price;

    @JSONField(name = "stock")
    private int Stock;

    @JSONField(name = "description")
    private String description;

    @JSONField(name = "categoryId")
    private long Category_Id;

    @JSONField(name = "categoryName")
    private String Category_Name;

    @JSONField(name = "status")
    private int Status;//0:下架 1:上架

    @JSONField(name = "imageUrl")
    private String ImageUrl;

    //构造
    public Product() {}

    public Product(long id, String productName, double productPrice, int stock,
                   String description, long categoryId, String categoryName,
                   int status, String imageUrl) {
        super(id);
        this.ProductName = productName;
        this.Price = productPrice;
        this.Stock = stock;
        this.description = description;
        this.Category_Id = categoryId;
        this.Category_Name = categoryName;
        this.Status = status;
        this.ImageUrl = imageUrl;
    }
}