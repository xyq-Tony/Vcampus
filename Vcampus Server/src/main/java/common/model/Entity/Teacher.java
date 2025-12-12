package common.model.Entity;

/**
 * 教师实体类。
 * <p>
 * 继承自 {@link User}，用于表示系统中的教师用户。
 * </p>
 */
public class Teacher extends User {

    /**
     * 使用已有的 {@link User} 对象构造教师对象。
     * <p>
     * 该构造方法会调用父类的拷贝构造，将用户信息复制到教师对象中。
     * </p>
     *
     * @param us 用户对象
     */
    public Teacher(User us) {
        super(us);
    }
}
