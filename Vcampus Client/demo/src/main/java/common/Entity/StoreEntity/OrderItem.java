// OrderItem.java
package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderItem extends BaseEntity {
    @JSONField(name = "orderId")
    private long order_id;//外键

    @JSONField(name = "productId")
    private long product_id;//外键

    @JSONField(name = "quantity")
    private int quantity;

    @JSONField(name = "price")
    private double price;

    public OrderItem(){};

    public OrderItem(long id, long order_id, long product_id, int quantity, double price) {
        super(id);
        this.order_id = order_id;
        this.product_id = product_id;
        this.quantity = quantity;
        this.price = price;
    }
}