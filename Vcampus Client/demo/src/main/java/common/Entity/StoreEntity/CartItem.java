// CartItem.java
package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CartItem extends BaseEntity {
    @JSONField(name = "cartId")
    private long cart_id;//外键

    @JSONField(name = "productId")
    private long product_id;//外键

    @JSONField(name = "quantity")
    private int quantity;

    @JSONField(name = "price")
    private double price;

    public CartItem(){}

    public CartItem(long id, long cart_id, long product_id, int quantity, double price){
        super(id);
        this.cart_id = cart_id;
        this.product_id = product_id;
        this.quantity = quantity;
        this.price = price;
    }
}