package common.Entity.libraryEntity.enums;

/**
 * 罚款记录状态枚举。
 *
 * <p>与数据库字段 {@code status} 整数代码显式映射，保证序列化/反序列化一致性。</p>
 */

public enum FineStatus {

    /**
     * 未缴纳
     */
    UNPAID(0),

    /**
     * 已缴纳
     */
    PAID(1),

    /**
     * 已豁免 如寒暑假内到期
     */
    WAIVED(2);

    /** 数据库中存储的整数代码。 */
    private final int code;

    /**
     * 构造器。
     *
     * @param code 数据库整数代码
     */
    FineStatus(int code) {
        this.code = code;
    }

    /**
     * 获取与该枚举常量关联的整数代码。
     *
     * @return 数据库中使用的整数代码
     */
    public int getCode() {
        return code;
    }

    /**
     * 根据数据库整数代码获取对应的 {@code FineStatus} 枚举。
     *
     * @param code 数据库中存储的整数值
     * @return 对应的枚举，若代码无效则返回 {@code null}
     */
    public static FineStatus fromCode(int code) {
        switch (code){
            case 0: return UNPAID;
            case 1: return PAID;
            case 2: return WAIVED;
            default: return null;
        }
    }

    /**
     * 根据字符串名称获取对应的 {@code FineStatus} 枚举。
     *
     * @param value 字符串值（忽略大小写）
     * @return 对应的枚举，若无匹配则返回 {@code null}
     */
    public static FineStatus fromString(String value){
        if(value != null){
            for(FineStatus status : FineStatus.values()){
                if(status.name().equalsIgnoreCase(value)){
                    return status;
                }
            }
        }
        return null;
    }
}
