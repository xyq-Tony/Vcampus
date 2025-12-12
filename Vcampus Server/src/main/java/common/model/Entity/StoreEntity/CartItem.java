package common.model.Entity.StoreEntity;

import common.model.Entity.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 购物车项实体类，表示购物车中的单个商品项。
 * 每个购物车项关联一个商品，并包含该商品的数量和价格信息。
 */
@Getter
@Setter
public class CartItem extends BaseEntity {
    /**
     * 购物车ID，外键关联到购物车表
     */
    private long cartId;

    /**
     * 商品ID，外键关联到商品表
     */
    private long productId;

    /**
     * 商品数量
     */
    private int quantity;

    /**
     * 商品价格
     */
    private double price;

    /**
     * 默认构造函数
     */
    public CartItem(){}

    /**
     * 带参数的构造函数，用于创建完整的购物车项对象
     *
     * @param id 购物车项ID
     * @param cart_id 购物车ID
     * @param product_id 商品ID
     * @param quantity 商品数量
     * @param price 商品价格
     */
    public CartItem(long id, long cart_id, long product_id, int quantity, double price){
        super(id);
        this.cartId = cart_id;
        this.productId = product_id;
        this.quantity = quantity;
        this.price = price;
    }
}