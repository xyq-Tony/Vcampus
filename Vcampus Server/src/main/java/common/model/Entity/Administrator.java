package common.model.Entity;

/**
 * 管理员实体类。
 * <p>
 * 继承自 {@link User}，用于表示系统中的管理员用户。
 * </p>
 */
public class Administrator extends User {

    /**
     * 使用已有的 {@link User} 对象构造管理员对象。
     * <p>
     * 该构造方法会调用父类的拷贝构造，将用户信息复制到管理员对象中。
     * </p>
     *
     * @param us 用户对象
     */
    public Administrator(User us) {
        super(us);
    }
}
