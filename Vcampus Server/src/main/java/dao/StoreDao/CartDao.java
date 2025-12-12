package dao.StoreDao;

import common.model.Entity.StoreEntity.Cart;
import dao.BaseDao;

import java.util.List;
import java.util.Optional;

/**
 * 购物车数据访问接口，提供购物车相关的数据库操作
 */
public interface CartDao extends BaseDao<Cart, Long> {
    /**
     * 根据用户ID查询购物车
     *
     * @param userId 用户ID
     * @return 包含购物车的Optional对象，如果存在则返回购物车，否则返回空Optional
     */
    Optional<Cart> findByUser(Long userId);

    /**
     * 清空指定用户的购物车
     *
     * @param userId 用户ID
     * @return 如果清空成功返回true，否则返回false
     */
    boolean clearCart(Long userId);
}