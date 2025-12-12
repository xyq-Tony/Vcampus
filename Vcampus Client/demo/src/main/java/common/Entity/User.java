package common.Entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 用户实体类，继承自 {@link BaseEntity}。
 * 包含用户的基本信息，如用户名、密码、角色、状态、邮箱、电话、真实姓名、性别以及头像。
 */
@Getter
@Setter
public class User extends BaseEntity {

    /** 用户名 */
    private String username;

    /** 密码 */
    private String password;

    /** 角色，使用 UserRole 枚举对应的值 */
    private Integer role;

    /** 用户状态 */
    private Integer status;

    /** 邮箱 */
    private String Email;

    /** 电话 */
    private String Phone;

    /** 真实姓名 */
    private String realName;

    /** 性别，true 表示男性，false 表示女性 */
    private Boolean Gender;

    /** 用户头像 */
    private String Avatar;

    /**
     * 默认构造方法，创建一个空的用户对象。
     */
    public User() {}

    /**
     * 使用所有属性构造用户对象。
     *
     * @param id 用户ID
     * @param username 用户名
     * @param password 密码
     * @param role 用户角色
     * @param Email 邮箱
     * @param Phone 电话
     * @param RealName 真实姓名
     * @param Gender 性别
     * @param Avatar 头像
     */
    public User(Long id, String username, String password, Integer role,
                String Email, String Phone, String RealName, Boolean Gender, String Avatar) {
        super(id);
        this.username = username;
        this.password = password;
        this.role = role;
        this.status = 1; // 默认启用
        this.Avatar = Avatar;
        this.Email = Email;
        this.Phone = Phone;
        this.realName = RealName;
        this.Gender = Gender;
    }

    /**
     * 使用另一个 {@link User} 对象初始化当前用户对象（拷贝构造）。
     *
     * @param us 需要拷贝的 {@link User} 对象
     */
    public User(User us) {
        super(us.getId());  // 调用父类的拷贝构造函数或传递id
        this.username = us.username;
        this.password = us.password;
        this.role = us.role;
        this.status = us.status;  // 拷贝status字段
        this.Email = us.Email;
        this.Phone = us.Phone;
        this.realName = us.realName;
        this.Gender = us.Gender;
        this.Avatar = us.Avatar;
    }

    /**
     * 返回用户对象的字符串表示。
     *
     * @return 用户信息的字符串
     */
    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", username='" + username + '\'' +
                ", name='" + getRealName() + '\'' +
                ", role=" + role +
                ", status=" + status +
                ", createdAt=" + getCreatedAt() +
                ", Avatar=" + getAvatar() +
                '}';
    }
}
