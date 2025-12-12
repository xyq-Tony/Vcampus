// Category.java
package common.Entity.StoreEntity;

import common.Entity.BaseEntity;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Category extends BaseEntity {
    @JSONField(name = "name")
    private String name;

    @JSONField(name = "parentId")
    private long parent_id;//外键

    public Category() {}

    public Category(String name, long id, long parent_id) {
        super(id);
        this.name = name;
        this.parent_id = parent_id;
    }
}