package common.Entity.libraryEntity;

import lombok.Getter;
import lombok.Setter;
import common.Entity.libraryEntity.enums.BorrowStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

import common.Entity.BaseEntity;

/**
 * 借阅记录实体类。
 *
 * <p>每条记录对应一个用户（{@code userId}）与一本图书副本（{@code itemId}）的借阅关系。</p>
 *
 * <p>使用 Lombok 自动生成 Getter/Setter 方法，继承自 {@link common.Entity.BaseEntity}。</p>
 */
@Getter
@Setter
public class Borrow extends BaseEntity {
    /** 被借阅图书的书名。 */
    private String title;
    /** 被借阅的图书副本 ID。 */
    private Long itemId;
    /** 借阅用户的 ID。 */
    private Long userId;
    /** 被借阅图书的 ISBN。 */
    private String isbn;
    /** 实际借阅日期。 */
    private LocalDate borrowDate;
    /** 实际归还日期；若尚未归还，则为 {@code null}。 */
    private LocalDate returnDate;
    /** 应归还日期（最后期限）。 */
    private LocalDate dueDate;
    /** 当前借阅状态，取值参考 {@link BorrowStatus}。 */
    private BorrowStatus status;
}