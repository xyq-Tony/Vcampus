package common.Entity.libraryEntity;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;
import common.Entity.libraryEntity.enums.BookStatus;
import common.Entity.BaseEntity;

/**
 * 图书副本实体类，对应某一本书的具体物理副本。
 *
 * <p>每个 {@code BookItem} 通过唯一的 {@code id} 标识，并关联到一本 {@link Book}（通过 {@code isbn}）。</p>
 *
 * <p>使用 Lombok 自动生成 Getter/Setter 方法，继承自 {@link common.Entity.BaseEntity}。</p>
 */
@Getter
@Setter
public class BookItem extends BaseEntity{
    /** 关联的图书 ISBN。 */
    private String isbn;
    /** 副本主键 ID。 */
    private Long id;
    /** 副本当前状态，取值参考 {@link BookStatus}。 */
    private BookStatus status;
    /** 副本在馆内的物理位置。 */
    private String location;
    /** 是否在馆：1 表示在馆，0 表示不在馆。 */
    private Integer inLibrary;
    /** 是否可借：1 表示可借，0 表示不可借。 */
    private Integer available;
    /** 当前预约该副本的排队人数。 */
    private Integer queue;

}
