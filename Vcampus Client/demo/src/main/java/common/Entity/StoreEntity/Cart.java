// Cart.java
package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Cart extends BaseEntity {
    @JSONField(name = "userId")
    private long user_id;//外键

    public Cart() {}

    public Cart(long id, long user_id) {
        super(id);
        this.user_id = user_id;
    }
}