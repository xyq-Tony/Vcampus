package common.Entity;

import common.util.DateUtils;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 基础实体类，包含通用字段
 * 所有实体类的基类，提供创建时间、更新时间、逻辑删除等通用字段
 */
@Getter
@Setter
public abstract class BaseEntity {
    private Long id;// id
    private LocalDateTime createdAt;//创建时间
    private LocalDateTime updatedAt;//更新时间
    private Integer isDeleted = 0;//逻辑删除状态 0:未删除 1:删除

    /**
     * 默认构造函数，自动设置创建时间和更新时间
     */
    protected BaseEntity() {
        this.createdAt = DateUtils.now();
        this.updatedAt = this.createdAt;
    }

    /**
     * 带ID的构造函数
     */
    protected BaseEntity(Long id) {
        this();
        this.id = id;
    }

    /**
     * 设置主键ID
     */
    public void setId(Long id) {
        this.id = id;
        this.updateTimestamps();
    }

    /**
     * 设置逻辑删除状态
     */
    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
        this.updateTimestamps();
    }

    /**
     * 检查是否已逻辑删除
     */
    public boolean isDeleted() {
        return isDeleted != null && isDeleted == 1;
    }

    /**
     * 标记为已删除
     */
    public void markAsDeleted() {
        this.isDeleted = 1;
        this.updateTimestamps();
    }

    /**
     * 标记为未删除
     */
    public void markAsUndeleted() {
        this.isDeleted = 0;
        this.updateTimestamps();
    }

    /**
     * 更新时间戳（将更新时间设置为当前时间）
     */
    public void updateTimestamps() {
        this.updatedAt = DateUtils.now();
        // 如果创建时间为空，也设置为当前时间
        if (this.createdAt == null) {
            this.createdAt = this.updatedAt;
        }
    }

    /**
     * 获取创建时间的格式化字符串
     */
    public String getCreatedAtFormatted() {
        return DateUtils.format(createdAt);
    }

    /**
     * 获取更新时间的格式化字符串
     */
    public String getUpdatedAtFormatted() {
        return DateUtils.format(updatedAt);
    }

    /**
     * 检查是否为新建对象（ID为空）
     */
    public boolean isNew() {
        return id == null || id == 0L;
    }

    /**
     * 返回实体对象的字符串表示形式。
     *
     * @return 字符串形式，包含 id、创建时间、更新时间、逻辑删除状态
     */
    @Override
    public String toString() {
        return this.getClass().getSimpleName() + "{" +
                "id=" + id +
                ", createdAt=" + getCreatedAtFormatted() +
                ", updatedAt=" + getUpdatedAtFormatted() +
                ", isDeleted=" + isDeleted +
                '}';
    }

    /**
     * 判断两个实体是否相等（基于 ID 判断）。
     *
     * @param o 对象
     * @return 如果 ID 相同则返回 {@code true}
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        BaseEntity that = (BaseEntity) o;
        return id != null && id.equals(that.id);
    }

    /**
     * 返回哈希值（基于 ID）。
     *
     * @return 哈希值
     */
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}