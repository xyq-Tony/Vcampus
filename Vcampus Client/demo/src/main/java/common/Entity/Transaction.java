package common.Entity;

import common.Entity.BaseEntity;
import common.Entity.User;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * {@code Transaction} 表示账户交易记录实体类，继承自 {@link BaseEntity}。
 * <p>
 * 包含用户ID、账户ID、用户名、交易金额、交易类型、交易时间、描述信息和状态。
 * 交易类型与数据库保持一致，例如 0 表示收入，1 表示支出。
 * </p>
 */
@Getter
@Setter
public class Transaction extends BaseEntity {

    /**
     * 用户ID，表示交易所属用户
     */
    private Long userId;

    /**
     * 账户ID，表示交易所属账户
     */
    private Long accountId;

    /**
     * 用户名
     */
    private String username;

    /**
     * 交易金额
     */
    private BigDecimal amount;

    /**
     * 交易创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 交易类型，数据库中定义的类型
     * 例如 0 表示收入，1 表示支出
     */
    private Integer transactionType; // 跟数据库一致

    /**
     * 交易描述信息
     */
    private String description;

    /**
     * 交易状态
     */
    private Integer status;

    /**
     * 无参构造函数
     */
    public Transaction() {}

    /**
     * 返回交易对象的字符串表示形式，包含ID、用户名、金额、交易类型和创建时间
     *
     * @return 字符串形式的交易信息
     */
    @Override
    public String toString() {
        return "Transaction{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", amount=" + amount +
                ", transactionType=" + transactionType +
                ", createdAt=" + createdAt +
                '}';
    }

}
