package common.constant;

import lombok.Getter;

/**
 * 结果状态码枚举
 */
@Getter
public enum ResultCode {
    /**
     * 成功
     */
    SUCCESS(200, "操作成功"),

    /**
     * 系统错误
     */
    ERROR(500, "系统错误，请稍后重试"),

    /**
     * 参数错误
     */
    PARAM_ERROR(400, "参数错误"),

    /**
     * 未认证
     */
    UNAUTHORIZED(401, "未登录或登录已过期"),

    /**
     * 无权限
     */
    FORBIDDEN(403, "无访问权限"),

    /**
     * 资源不存在
     */
    NOT_FOUND(404, "资源不存在"),

    /**
     * 业务逻辑错误
     */
    BUSINESS_ERROR(1000, "业务逻辑错误"),

    /**
     * 数据库操作错误
     */
    DATABASE_ERROR(1001, "数据库操作失败"),

    /**
     * 网络错误
     */
    NETWORK_ERROR(1002, "网络连接失败"),

    /**
     * 文件操作错误
     */
    FILE_ERROR(1003, "文件操作失败");

    private final int code;
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

}
