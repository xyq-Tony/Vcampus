package common.Entity.bankEntity;

import common.Entity.BaseEntity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * {@code BankAccount} 表示银行账户实体类，继承自 {@link BaseEntity}。
 * <p>
 * 包含账户所属用户、余额、存款限制、状态、更新时间以及用户名等字段，
 * 用于描述单个银行账户的信息。
 * </p>
 */
@Getter
@Setter
public class BankAccount extends BaseEntity {
    /**
     * 用户 ID，表示账户所属用户。
     */
    private Long userId;

    /**
     * 账户余额。
     */
    private BigDecimal balance; //余额

    /**
     * 一次最大存款限制。
     */
    private BigDecimal limit; //一次最大存款限制

    /**
     * 账户状态：通常 1 表示启用，0 表示禁用。
     */
    private Integer status;

    /**
     * 账户信息最后一次更新时间。
     */
    private LocalDateTime updatedAt;

    /**
     * 用户名。
     */
    private String username;

    /**
     * 无参构造函数，创建一个空的 {@code BankAccount} 实例。
     */
    public BankAccount(){}

    /**
     * 带参构造函数，用于快速创建 {@code BankAccount} 实例。
     *
     * @param id        账户 ID（继承自 {@link BaseEntity}）
     * @param username  用户名
     * @param userId    用户 ID
     * @param balance   初始余额
     * @param limit     最大存款限制
     * @param status    账户状态
     * @param time      更新时间
     */
    public BankAccount(Long id, String username, Long userId, BigDecimal balance,
                       BigDecimal limit, Integer status, LocalDateTime time) {
        super(id);
        this.userId = userId;
        this.username = username;
        this.balance = balance;
        this.limit = limit;
        this.status = 1; // 默认启用
        this.updatedAt = time;
    }

    /**
     * 返回账户对象的字符串表示形式，包含用户 ID、用户名、余额、限制、状态和更新时间。
     *
     * @return 字符串形式的账户信息
     */
    @Override
    public String toString() {
        return "User{" +
                "userId=" + getUserId() +
                ", username='" + getUsername() + '\'' +
                ", balance=" + getBalance() +
                ", limit=" + getLimit() +
                ", status=" + getStatus() +
                ", updatedAt=" + getUpdatedAt() +
                '}';
    }
}
