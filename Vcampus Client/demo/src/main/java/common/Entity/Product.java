package common.Entity;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Product extends BaseEntity{
    private String ProductName;
    private double Price;
    private int Stock;
    private String description;
    private long CategoryId;
    private String CategoryName;
    private int Status;//0:下架 1:上架
    private String ImageUrl;
    //构造
    public Product() {}
    public Product(String ProductName, double ProductPrice, int Stock, String description, long Categoryid,String categoryName, int status, String imageUrl) {
        this.ProductName = ProductName;
        this.Price = ProductPrice;
        this.Stock = Stock;
        this.description = description;
        this.CategoryId = Categoryid;
        this.CategoryName = categoryName;
        this.Status = status;
        this.ImageUrl = imageUrl;
    }
}