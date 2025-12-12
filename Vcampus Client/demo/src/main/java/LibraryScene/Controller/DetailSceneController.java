package LibraryScene.Controller;

import Client.ClientService;
import LibraryScene.LibraryClientService;
//import LibraryScene.Model.BookDetail;
import common.Entity.Session;
import common.Entity.libraryEntity.BookItem;
import MainScene.MainSceneController;
import common.Entity.libraryEntity.BookItem;
import common.Entity.libraryEntity.Book;
import common.network.Response;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.util.*;
/**
 * 图书详情界面控制器。
 *
 * <p>负责展示单本图书的元数据及馆藏副本列表，并提供在线借阅功能。</p>
 */
public class DetailSceneController {
    private static final Logger logger = LoggerFactory.getLogger(DetailSceneController.class);

    private MainSceneController mainController;
    private final LibraryClientService libraryClientService = LibraryClientService.getInstance();
    ClientService clientService = ClientService.getInstance();

    private String currentBookIsbn;

    // ====== 顶部详情区 ======
    @FXML private Label titleLabel;
    @FXML private Label publisherLabel;
    @FXML private Label isbnLabel;
    @FXML private Label authorLabel;
    @FXML private Label categoryLabel;


    // ====== 馆藏信息表 ======
    @FXML private TableView<Map<String, Object>> copiesTable;
    @FXML private TableColumn<Map<String, Object>, String> id;
    @FXML private TableColumn<Map<String, Object>, String> locationColumn;
    @FXML private TableColumn<Map<String, Object>, String> statusColumn;
    @FXML private TableColumn<Map<String, Object>, Void> borrowColumn; // 借阅按钮列


    private ObservableList<Map<String, Object>> copyData = FXCollections.observableArrayList();

    /**
     * JavaFX 初始化回调。
     *
     * <p>完成表格列绑定、按钮列渲染等初始化工作。</p>
     */
    @FXML
    private void initialize() {
        copiesTable.setItems(copyData);
        // 初始化馆藏信息表  列绑定
        id.setCellValueFactory(c ->
        new javafx.beans.property.SimpleStringProperty(
                Objects.toString(c.getValue().get("id"), "")
                ));
        locationColumn.setCellValueFactory(c->
                new javafx.beans.property.SimpleStringProperty(
                        Objects.toString(c.getValue().get("location"), "")
                ));
        statusColumn.setCellValueFactory(c->
                new javafx.beans.property.SimpleStringProperty(
                        Objects.toString(c.getValue().get("status"), "")
                ));

        setupBorrowButtonColumn();      // 初始化借阅按钮列
    }

    /**
     * 注入主场景控制器，便于跨场景通信。
     *
     * @param mainController 主场景实例
     */
    public void setMainController(MainSceneController mainController) {
        this.mainController = mainController;
    }

    /**
     * 外部调用入口：加载指定图书的详情及副本列表。
     *
     * @param bookData 图书元数据（至少包含 isbn）
     */
    public void setBookData(Map<String, Object> bookData) {
        // 从传递的数据中提取图书信息
        currentBookIsbn = (String) bookData.get("isbn");

        // 加载图书详细信息
        loadBookDetail(currentBookIsbn);

        // 加载馆藏信息
        loadBookCopies(currentBookIsbn);
    }

    /**
     * 根据 ISBN 加载图书元数据并刷新界面。
     * @param isbn 图书 ISBN
     */
    private void loadBookDetail(String isbn) {
        try {
            Response<?> response = libraryClientService.getBookDetails(isbn);

            if (response.isSuccess()) {
                Book book = (Book) response.getData();

                // 更新UI显示图书详情
                titleLabel.setText("题名/责任者: " + book.getTitle());
                publisherLabel.setText("出版社: " + book.getPublisher());
                isbnLabel.setText("ISBN: " + book.getIsbn());
                authorLabel.setText("个人责任者: " + book.getAuthor());
                categoryLabel.setText("中图法分类号: " + book.getCategory());
//                stockLabel.setText("馆藏复本数: " + book.getStock());
//                availableLabel.setText("可借复本数: " + book.getAvailable());
            } else {
                showAlert("错误", "获取图书详情失败: " + response.getMsg());
            }
        } catch (Exception e) {
            logger.error("加载图书详情失败", e);
            showAlert("错误", "加载图书详情失败: " + e.getMessage());
        }
    }

    /**
     * 根据 ISBN 加载馆藏副本列表并刷新表格。
     *
     * @param isbn 图书 ISBN
     */
    private void loadBookCopies(String isbn) {
        try {
            Response<?> response = libraryClientService.getBookItems(isbn);

            if (response.isSuccess()) {
                List<BookItem> bookItems = (List<BookItem>) response.getData();
                copyData.clear();

                for (BookItem item : bookItems) {
                    Map<String, Object> itemData = new HashMap<>();
                    itemData.put("id", item.getId());
                    itemData.put("location", item.getLocation());
                    itemData.put("status", item.getStatus().toString());
                    itemData.put("inLibrary", item.getInLibrary());
                    itemData.put("available", item.getAvailable());
                    itemData.put("queue", item.getQueue());

                    copyData.add(itemData);
                }
            } else {
                showAlert("错误", "获取馆藏信息失败: " + response.getMsg());
            }
        } catch (Exception e) {
            logger.error("加载馆藏信息失败", e);
            showAlert("错误", "加载馆藏信息失败: " + e.getMessage());
        }
    }
    /**
     * 刷新副本表格。
     *
     * <p>实际调用 {@link #loadBookCopies(String)} 并传入当前图书 ISBN。</p>
     *
     * @param isbn 图书 ISBN（当前实现未使用，可留作扩展）
     */
    private void refreshCopiesTable(String isbn) {
        loadBookCopies(currentBookIsbn);
    }

    /**
     * 为副本表格添加“借阅”按钮列。
     *
     * <p>仅当副本状态为 {@code AVAILABLE} 且可借数量大于 0 时启用按钮。</p>
     */
    private void setupBorrowButtonColumn() {
        if (borrowColumn == null) return;

        borrowColumn.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("借阅");

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Map<String, Object> row = getTableView().getItems().get(getIndex());

                    // 检查是否可以借阅
                    boolean canBorrow = "AVAILABLE".equals(row.get("status")) &&
                            (Integer) row.get("available") > 0;
                    btn.setDisable(!canBorrow);

                    btn.setOnAction(e -> {
                        Long id = (Long) row.get("id");
                        handleBorrow(id);
                    });

                    setGraphic(btn);
                }
            }
        });
    }
    /**
     * 执行借阅动作。
     *
     * <p>先检查用户登录状态，再调用服务层接口，成功后刷新副本列表。</p>
     *
     * @param itemId 副本主键
     */
    private void handleBorrow(Long itemId) {
        Session session = libraryClientService.getClientService().getClientThread().getCurrentSession();

        // 检查用户是否已登录
        if(session==null||!session.isLoggedIn()){
            showAlert("未登录","请先登录后再使用该功能");
            return;
        }
        Long userId=session.getUserId();
        try {
            Response<?> res = libraryClientService.borrowBook(itemId,userId);

            if (res.isSuccess()) {
                // 借阅成功后刷新馆藏信息
                loadBookCopies(currentBookIsbn);
                showAlert("借阅成功",res.getMsg());
            }
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("借阅失败");
            alert.setHeaderText(null);
            alert.setContentText("借阅失败，发生异常: " + e.getMessage());
            alert.showAndWait();
        }
    }

    /**
     * 弹出信息对话框。
     *
     * @param title   标题
     * @param message 内容
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
