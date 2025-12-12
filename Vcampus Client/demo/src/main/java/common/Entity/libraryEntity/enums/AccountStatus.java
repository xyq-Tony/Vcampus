package common.Entity.libraryEntity.enums;

/**
 * 图书馆用户账号状态枚举。
 *
 * <p>决定用户在系统中的可用性及操作权限：</p>
 * <ul>
 *   <li>{@link #ACTIVE} - 正常可用，允许借阅、预约等全部操作。</li>
 *   <li>{@link #SUSPENDED} - 已被冻结，可能由于欠费、违规等原因，禁止借阅。</li>
 *   <li>{@link #DEACTIVATED} - 已注销，不再具备任何图书馆权限。</li>
 * </ul>
 */
public enum AccountStatus {

    /**
     * 正常可用，允许借阅、预约等操作
     */
    ACTIVE,

    /**
     * 已被冻结，可能由于欠费、违规等原因，禁止借阅
     */
    SUSPENDED,

    /**
     * 已注销，不再具备任何图书馆权限
     */
    DEACTIVATED;

    /**
     * 根据字符串值获取对应的 {@code AccountStatus}  枚举
     * @param value 字符串值
     * @return 对应的 MembershipStatus，若无匹配则返回{@code null}
     */
    public static AccountStatus fromString(String value) {
        if (value != null) {
            for (AccountStatus status : AccountStatus.values()) {
                if (status.name().equalsIgnoreCase(value)) {
                    return status;
                }
            }
        }
        return null;
    }
}