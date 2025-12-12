// Order.java
package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Order extends BaseEntity {
    @JSONField(name = "userId")
    private long user_id;//外键

    @JSONField(name = "orderNumber")
    private String order_number;//订单号

    @JSONField(name = "totalAmount")
    private double total_amount;//订单总金额

    @JSONField(name = "status")
    private int status;//0:未支付 1:已支付 2:已取消

    public Order(){}

    public Order(long id, long user_id, String order_number, double total_amount, int status){
        super(id);
        this.user_id = user_id;
        this.order_number = order_number;
        this.total_amount = total_amount;
        this.status = status;
    }
}