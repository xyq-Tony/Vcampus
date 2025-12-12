package LibraryScene.Controller;

import LibraryScene.LibraryClientService;
import common.network.Response;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;
/**
 * 新增图书对话框控制器。
 *
 * <p>负责接收用户输入的图书信息，通过 {@link LibraryClientService} 提交到服务端，
 * 并反馈操作结果。</p>
 */
public class AddNewBookDialogController {

    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField publisherField;
    @FXML private TextField isbnField;
    @FXML private TextField stockField;
    @FXML private TextField categoryField;
    @FXML private Button confirmButton;
    @FXML private Button cancelButton;

    private final LibraryClientService libraryClientService = LibraryClientService.getInstance();

    /**
     * 初始化事件绑定。
     */
    @FXML
    private void initialize() {
        confirmButton.setOnAction(e -> handleConfirm());
        cancelButton.setOnAction(e -> handleCancel());
    }

    /**
     * 确认新增图书。
     *
     * <p>校验输入完整性及合法性，构造图书信息并通过服务层提交。</p>
     */
    private void handleConfirm() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String publisher = publisherField.getText().trim();
        String isbn = isbnField.getText().trim();
        String stockText = stockField.getText().trim();
        String category=  categoryField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || publisher.isEmpty() || isbn.isEmpty() || stockText.isEmpty()||category.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "输入不完整", "请填写所有字段！");
            return;
        }

        int stock;
        try {
            stock = Integer.parseInt(stockText);
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "输入错误", "库存数量必须是数字！");
            return;
        }

        // 构建图书信息 Map
        Map<String, Object> bookInfo = new HashMap<>();
        bookInfo.put("title", title);
        bookInfo.put("author", author);
        bookInfo.put("publisher", publisher);
        bookInfo.put("isbn", isbn);
        bookInfo.put("stock", stock);
        bookInfo.put("category",category);

        // 调用 service
        Response<String> response = libraryClientService.addNewBook(bookInfo);

        if (response.isSuccess()) {
            showAlert(Alert.AlertType.INFORMATION, "成功", "图书添加成功！");
            closeDialog();
        } else {
            showAlert(Alert.AlertType.ERROR, "失败", "添加失败: " + response.getMsg());
        }
    }

    /**
     * 取消按钮逻辑。
     */
    private void handleCancel() {
        closeDialog();
    }

    /**
     * 关闭对话框
     */
    private void closeDialog() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    /**
     * 弹出提示框。
     *
     * @param type  消息类型
     * @param title 标题
     * @param msg   内容
     */
    private void showAlert(Alert.AlertType type, String title, String msg) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
