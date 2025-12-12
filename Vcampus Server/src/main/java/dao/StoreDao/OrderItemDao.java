package dao.StoreDao;

import common.model.Entity.StoreEntity.OrderItem;
import common.model.Entity.StoreEntity.Product;
import dao.BaseDao;

import java.util.List;
import java.util.Optional;

/**
 * 订单项数据访问接口，提供订单项相关的数据库操作
 */
public interface OrderItemDao extends BaseDao<OrderItem, Long> {
    /**
     * 根据订单ID查询订单项列表
     *
     * @param orderId 订单ID
     * @return 订单项列表
     */
    List<OrderItem> findByOrder(long orderId);

    /**
     * 根据订单ID删除订单项
     *
     * @param orderId 订单ID
     * @return 如果删除成功返回true，否则返回false
     */
    boolean deleteByOrder(Long orderId);
}