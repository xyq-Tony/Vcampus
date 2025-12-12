package LibraryScene.Controller;


import LibraryScene.LibraryClientService;
import common.Entity.libraryEntity.Book;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.geometry.Insets;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;

/**
 * 图书管理界面控制器。
 *
 * <p>提供图书检索、库存调整、整书删除、新书添加等管理员功能。</p>
 */
public class ManagementController {
    private static final Logger logger = LoggerFactory.getLogger(ManagementController.class);

    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private TableView<Map<String,Object>> bookTable;            // 检索后展示的图书表格
    @FXML private TableColumn<Map<String,Object>,String> titleColumn;
    @FXML private TableColumn<Map<String,Object>,String> authorColumn;
    @FXML private TableColumn<Map<String,Object>,String> publisherColumn;
    @FXML private TableColumn<Map<String,Object>,String> isbnColumn;
    @FXML private TableColumn<Map<String,Object>,Integer> stockColumn;
    @FXML private Button stockManageButton;     // 库存管理按钮
    @FXML private Button deleteBookButton;      // 删除图书按钮
    @FXML private Button addBookButton;         // 添加新书按钮  已完成

    private final LibraryClientService libraryClientService = LibraryClientService.getInstance();
    private final ObservableList<Map<String,Object>> bookList = FXCollections.observableArrayList();
    /**
     * JavaFX 初始化回调。
     *
     * <p>完成表格列绑定、按钮事件注册等初始化工作。</p>
     */
    @FXML
    public void initialize() {
        // 列绑定
        // 书名列绑定
        titleColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("title")));
        // 作者列绑定
        authorColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("author")));
        // 出版社列绑定
        publisherColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("publisher")));
        // isbn 列绑定
        isbnColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("isbn")));
        // 库存列绑定
        stockColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty((Integer) c.getValue().get("stock")).asObject());

        bookTable.setItems(bookList);

        searchButton.setOnAction(e -> handleSearch());
        stockManageButton.setOnAction(e -> handleStockManage());
        deleteBookButton.setOnAction(e -> handleDelete());
        addBookButton.setOnAction(e -> handleAddNewBook());
    }


    /**
     * 根据 ISBN 搜索图书并刷新表格。
     *
     * <p>管理员搜索固定按 ISBN 精确匹配。</p>
     */
    private void handleSearch() {
        String keyword = searchField.getText().toString().trim();      // 获取输入框输入为String
        if (keyword.isEmpty()) {
            showAlert("提示", "请输入搜索关键词");
            return;
        }

        Response<?> response=libraryClientService.searchBooksByField(keyword,"isbn");

        if(!response.isSuccess()){
            showAlert("失败","载入图书失败"+response.getMsg());
        }

        List<Book> searchResults = (List<Book>) response.getData();

        bookTable.getItems().clear();

        if(searchResults == null ||searchResults.isEmpty()){
            showAlert("提示","未找到相关图书");
        }else{

            for (Book book : searchResults) {
                Map<String, Object> bookMap = new HashMap<>();
                bookMap.put("title", book.getTitle());
                bookMap.put("author", book.getAuthor());
                bookMap.put("publisher", book.getPublisher());
                bookMap.put("isbn", book.getIsbn());
                bookMap.put("stock", book.getStock());

                bookTable.getItems().add(bookMap);
            }
        }
    }

    /**
     * 库存管理：对选中图书进行库存增量调整。
     *
     * <p>弹出对话框输入增量（正数增加，负数减少）。</p>
     */
    private void handleStockManage() {
        Map<String, Object> selectedRow = bookTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showAlert("提示", "请先选择要管理库存的图书！");
            return;
        }

        String isbn = (String) selectedRow.get("isbn");
        String title = (String) selectedRow.get("title");       // 不需要提取？
        Integer currentStock = (Integer) selectedRow.get("stock");

        TextInputDialog dialog = new TextInputDialog("0");
        dialog.setTitle("库存管理");
        dialog.setHeaderText("当前库存: " + currentStock);
        dialog.setContentText("请输入库存变化数量（正数增加，负数减少）：");

        dialog.showAndWait().ifPresent(input -> {
            try {
                int delta = Integer.parseInt(input);
                if (delta == 0) return;

                new Thread(() -> {
                    Response<?> res = libraryClientService.manageStock(isbn, delta);

                    if (LibraryClientService.isResponseSuccessful(res)) {
                        Platform.runLater(() -> {

                            int newStock = currentStock + delta;
                            selectedRow.put("stock", newStock);

                            bookTable.refresh();
                            showAlert("成功", "库存更新成功！");

                            handleSearch();
                        });
                    } else {
                        Platform.runLater(() ->
                                showAlert("错误", "库存更新失败: " + LibraryClientService.getResponseErrorMessage(res))
                        );
                    }
                }).start();

            } catch (NumberFormatException e) {
                showAlert("错误", "请输入有效的整数！");
            }
        });
    }
    /**
     * 删除整本书（含所有副本）。
     *
     * <p>弹出确认对话框，确认后后台线程执行删除。</p>
     */
    private void handleDelete() {

        Map<String, Object> selectedRow = bookTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showAlert("提示", "请先选择要删除的图书！");
            return;
        }

        String isbn = (String) selectedRow.get("isbn");
        String title = (String) selectedRow.get("title");

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "确认删除整本书及其所有副本？\n书名: " + title,
                ButtonType.OK, ButtonType.CANCEL);

        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.OK) {
                new Thread(() -> {
                    Response<?> res = libraryClientService.deleteBook(isbn);

                    if (LibraryClientService.isResponseSuccessful(res)) {
                        Platform.runLater(() -> {
                            // 从表格中移除选中的行
                            bookTable.getItems().remove(selectedRow);
                            showAlert("成功", "删除图书成功！");
                        });
                    } else {
                        Platform.runLater(() ->
                                showAlert("错误", "删除失败: " + LibraryClientService.getResponseErrorMessage(res))
                        );
                    }
                }).start();
            }
        });
    }

    /**
     * 打开“添加新书”模态对话框。
     */
    private void handleAddNewBook() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/Library/AddNewBookDialog.fxml")); // 路径按实际来
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("添加新书");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法打开添加窗口");
        }
    }

    /**
     * 弹出信息对话框。
     *
     * @param title 标题
     * @param msg   内容
     */
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.showAndWait();
    }
}
