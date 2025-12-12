package common.Entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 会话实体类，保存用户的基本身份信息、会话状态以及网络连接状态。
 */
@Getter
@Setter
public class Session {

    // =======================
    // 基本身份信息
    // =======================

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 邮箱 */
    private String email;

    /** 用户角色（0 管理员, 1 教师, 2 学生） */
    private Integer role;

    /** 真实姓名 */
    private String realName;

    // =======================
    // 会话状态
    // =======================

    /** 用户登录状态 */
    private boolean isLoggedIn;

    /** 服务器会话ID */
    private String sessionId;

    /** 登录时间戳 */
    private long loginTime;

    /** 用户最后活动时间戳 */
    private long lastActivityTime;

    // =======================
    // 连接状态
    // =======================

    /** 用户网络连接状态 */
    private boolean isOnline;
}
