package dao;

import java.util.List;
import java.util.Optional;

/**
 * 基础DAO接口
 * @param <T> 实体类型
 * @param <ID> 主键类型
 */
public interface BaseDao<T, ID> {

    /**
     * 根据ID查询
     */
    Optional<T> findById(ID id);
    /**
     * 查询所有
     */
    List<T> findAll();
    /**
     * 保存实体
     */
    boolean save(T entity);
    /**
     * 更新实体
     */
    boolean update(T entity);
    /**
     * 根据ID删除
     */
    boolean deleteById(ID id);
    /**
     * 统计总数
     */
    long count();
}
