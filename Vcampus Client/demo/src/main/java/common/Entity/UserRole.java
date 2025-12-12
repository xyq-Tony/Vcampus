package common.Entity;

import lombok.Getter;

/**
 * 用户角色枚举类，定义系统中的三种用户角色：管理员、教师和学生。
 * 每个角色包含编码、描述以及数据库对应的角色代码。
 */
@Getter
public enum UserRole {

    /** 管理员角色 */
    ADMIN(0, "管理员", "admin"),

    /** 学生角色 */
    STUDENT(2, "学生", "student"),

    /** 教师角色 */
    TEACHER(1, "教师", "teacher");

    /** 角色编码 */
    private final int code;

    /** 角色描述 */
    private final String description;

    /** 数据库对应的角色代码，映射 t_role.role_code */
    private final String dbCode;

    /**
     * 构造方法，初始化用户角色枚举。
     *
     * @param code 角色编码
     * @param description 角色描述
     * @param dbCode 数据库对应的角色代码
     */
    UserRole(int code, String description, String dbCode) {
        this.code = code;
        this.description = description;
        this.dbCode = dbCode;
    }

    /**
     * 根据角色编码获取对应的 {@link UserRole} 枚举。
     *
     * @param code 角色编码
     * @return 对应的 {@link UserRole} 枚举
     * @throws IllegalArgumentException 如果编码无效
     */
    public static UserRole fromCode(int code) {
        for (UserRole role : UserRole.values()) {
            if (role.getCode() == code) {
                return role;
            }
        }
        throw new IllegalArgumentException("无效的角色代码: " + code);
    }
}
