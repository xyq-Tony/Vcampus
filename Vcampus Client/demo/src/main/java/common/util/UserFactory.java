package common.util;

import common.Entity.Administrator;
import common.Entity.Student;
import common.Entity.Teacher;
import common.Entity.User;

/**
 * 用户工厂类，根据通用 {@link User} 对象的角色信息，
 * 创建对应的具体用户对象，如 {@link Administrator}、{@link Student} 或 {@link Teacher}。
 */
public class UserFactory {

    /**
     * 根据通用 {@link User} 对象的角色信息，返回对应的具体用户对象。
     * <p>
     * 角色映射关系如下：
     * <ul>
     *     <li>0 -> {@link Administrator}</li>
     *     <li>1 -> {@link Student}</li>
     *     <li>2 -> {@link Teacher}</li>
     *     <li>其他 -> 返回原始 {@link User} 对象</li>
     * </ul>
     *
     * @param us 通用用户对象，必须包含 role 信息
     * @return 对应角色的具体用户对象，如果角色未知则返回原始对象
     */
    public User switchToSpecificUser(User us){
        User ret;
        Integer role = us.getRole();
        switch (role) {
            case 0 -> {
                ret = new Administrator(us);
            }
            case 1 -> {
                ret = new Student(us);
            }
            case 2 -> {
                ret = new Teacher(us);
            }
            default -> {
                ret = us;
            }
        }
        return ret;
    }
}
