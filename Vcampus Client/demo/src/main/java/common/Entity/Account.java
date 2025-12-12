package common.Entity;

import common.Entity.BaseEntity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * {@code Account} 表示银行账户实体类，继承自 {@link BaseEntity}。
 * <p>
 * 包含账户ID、所属用户ID、账户名、余额、一次最大存款限制、状态、
 * 创建时间和更新时间等信息。
 * </p>
 */
@Getter
@Setter
public class Account extends BaseEntity {
    /**
     * 账户ID
     */
    private Long id;

    /**
     * 用户ID，表示账户所属用户
     */
    private Long userId;

    /**
     * 账户名
     */
    private String accountName;

    /**
     * 账户余额
     */
    private BigDecimal balance; //余额

    /**
     * 一次最大存款限制
     */
    private BigDecimal limit; //一次最大存款限制

    /**
     * 账户状态：通常 1 表示正常，0 表示冻结
     */
    private Integer status;

    /**
     * 账户创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 账户最后更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 无参构造函数，创建空的 {@code Account} 实例
     */
    public Account(){}

    /**
     * 带参构造函数，用于快速创建 {@code Account} 实例
     *
     * @param id             账户ID
     * @param userId         用户ID
     * @param accountName    账户名
     * @param balance        账户余额
     * @param maxDepositLimit 一次最大存款限制
     * @param status         账户状态
     * @param createdAt      创建时间
     * @param updatedAt      更新时间
     */
    public Account(Long id, Long userId, String accountName, BigDecimal balance, BigDecimal maxDepositLimit,
                   Integer status, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.userId = userId;
        this.accountName = accountName;
        this.balance = balance;
        this.limit = maxDepositLimit;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * 返回账户对象的字符串表示形式，包含用户ID、账户名、余额、存款限制、状态和更新时间
     *
     * @return 字符串形式的账户信息
     */
    @Override
    public String toString() {
        return "User{" +
                "userId=" + getUserId() + + '\'' +
                ", accountName='" + getAccountName() + '\'' +
                ", balance=" + getBalance() +
                ", limit=" + getLimit() +
                ", status=" + getStatus() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
}

