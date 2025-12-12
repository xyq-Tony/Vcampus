package dao.StoreDao;

import common.model.Entity.StoreEntity.Order;
import dao.BaseDao;

import java.util.List;
import java.util.Optional;

/**
 * 订单数据访问接口，提供订单相关的数据库操作
 */
public interface OrderDao extends BaseDao<Order, Long> {
    /**
     * 根据订单号查询订单
     *
     * @param orderNumber 订单号
     * @return 包含订单的Optional对象，如果存在则返回订单，否则返回空Optional
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * 根据用户ID查询订单列表
     *
     * @param userId 用户ID
     * @return 订单列表
     */
    List<Order> findByUser(Long userId);

    /**
     * 根据订单状态查询订单列表
     *
     * @param status 订单状态：0-未支付，1-已支付，2-已取消
     * @return 订单列表
     */
    List<Order> findByStatus(int status);

    /**
     * 根据用户ID和订单状态查询订单列表
     *
     * @param userId 用户ID
     * @param status 订单状态：0-未支付，1-已支付，2-已取消
     * @return 订单列表
     */
    List<Order> findByUserAndStatus(Long userId, int status);
}