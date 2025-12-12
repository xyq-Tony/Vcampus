package LibraryScene.Controller;

import Client.ClientService;
import LibraryScene.LibraryClientService;
import MainScene.MainSceneController;
import common.Entity.Session;
import common.Entity.libraryEntity.Borrow;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
/**
 * 个人图书馆场景控制器。
 *
 * <p>展示当前登录用户的借阅规则、在借记录及历史归还记录。</p>
 */
public class MyLibrarySceneController {

    private MainSceneController mainController;
    @FXML private Label maxBorrowLabel;
    @FXML private Label maxReserveLabel;

    // ---------- 借阅记录表 ----------
    @FXML private TableView<Map<String, Object>> borrowTable;
    @FXML private TableColumn<Map<String, Object>, String> titleColumn;
    @FXML private TableColumn<Map<String, Object>, String> isbnColumn;
    @FXML private TableColumn<Map<String, Object>, String> borrowDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> returnDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> dueDateColumn;
    @FXML private TableColumn<Map<String, Object>, String> statusColumn;

    // ---------- 归还记录表 ----------
    @FXML private TableView<Map<String, Object>> returnTable;
    @FXML private TableColumn<Map<String, Object>, String> titleColumn1;
    @FXML private TableColumn<Map<String, Object>, String> isbnColumn1;
    @FXML private TableColumn<Map<String, Object>, String> borrowDateColumn1;
    @FXML private TableColumn<Map<String, Object>, String> dueDateColumn1;
    @FXML private TableColumn<Map<String, Object>, String> outDueColumn;

    // 数据源
    private final ObservableList<Map<String, Object>> borrowRecords = FXCollections.observableArrayList();
    private final ObservableList<Map<String, Object>> returnRecords = FXCollections.observableArrayList();

    private final LibraryClientService libraryClientService = LibraryClientService.getInstance();    @FXML

    /**
     * JavaFX 初始化回调。
     *
     * <p>完成表格列绑定、加载用户规则及各类记录。</p>
     */
    public void initialize() {
        // 绑定借阅记录
        titleColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("title")));
        isbnColumn.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("isbn")));
        borrowDateColumn.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("borrowDate")));
        returnDateColumn.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("returnDate")));
        dueDateColumn.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("dueDate")));
        statusColumn.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("status")));
        borrowTable.setItems(borrowRecords);

        // 绑定归还记录
        titleColumn1.setCellValueFactory(c-> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("title")));
        isbnColumn1.setCellValueFactory(c->new  javafx.beans.property.SimpleStringProperty((String) c.getValue().get("isbn")));
        borrowDateColumn1.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("borrowDate")));
        dueDateColumn1.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("dueDate")));
        outDueColumn.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("outDue")));
        returnTable.setItems(returnRecords);

        ClientService clientService = ClientService.getInstance();
        Long userId = clientService.getClientThread().getCurrentSession().getUserId();

        // 加载用户信息和各类记录
        loadAccountInfo();
        loadBorrowRecords(userId);
        loadReturnRecords(userId);
    }


    /**
     * 根据当前登录用户角色加载借阅规则。
     */
    private void loadAccountInfo() {
        Session session=libraryClientService.getClientService().getClientThread().getCurrentSession();
        // 老师
        if(session.getRole()==1){
            maxBorrowLabel.setText("15");  // 示例
            maxReserveLabel.setText("5");  // 示例
        }
        // 学生
        if(session.getRole()==2){
            maxBorrowLabel.setText("10");
            maxReserveLabel.setText("5");
        }
    }

    /**
     * 加载当前用户的在借记录。
     *
     * @param userId 用户主键
     */
    private void loadBorrowRecords(Long userId) {
        Response<?> res = libraryClientService.getBorrowRecords(userId);
        if(!res.isSuccess()){
            showAlert("失败","载入借阅记录失败"+ res.getMsg());
            return;
        }
        List<Borrow> searchResult = (List<Borrow>) res.getData();
        // 清空表格内容
        borrowTable.getItems().clear();

        if(searchResult.isEmpty()|| searchResult==null){
            showAlert("提示","记录为空");
        }else{
            for(Borrow borrow : searchResult){
                Map<String, Object> borrowMap = new HashMap<>();
                borrowMap.put("title",borrow.getTitle());
                borrowMap.put("isbn",borrow.getIsbn());
                borrowMap.put("borrowDate",borrow.getBorrowDate());
                borrowMap.put("returnDate",borrow.getReturnDate());
                borrowMap.put("dueDate",borrow.getDueDate());
                borrowMap.put("status",borrow.getStatus());
                borrowRecords.add(borrowMap);
            }
        }
    }
    /**
     * 加载当前用户的历史归还记录。
     *
     * @param userId 用户主键
     */
    private void loadReturnRecords(Long userId) {
        Response<?> res = libraryClientService.getReturnRecords(userId);
        if(!res.isSuccess()){
            showAlert("失败","载入预约失败"+ res.getMsg());
            return;
        }
        List<Borrow> searchResult = (List<Borrow>) res.getData();
        // 清空表格内容
        borrowTable.getItems().clear();

        if(searchResult.isEmpty()|| searchResult==null){
            showAlert("提示","记录为空");
        }else{
            for(Borrow borrow : searchResult){
                Map<String, Object> borrowMap = new HashMap<>();
                borrowMap.put("title",borrow.getTitle());
                borrowMap.put("isbn",borrow.getIsbn());
                borrowMap.put("borrowDate",borrow.getBorrowDate());
                borrowMap.put("returnDate",borrow.getReturnDate());
                borrowMap.put("dueDate",borrow.getDueDate());
                borrowMap.put("status",borrow.getStatus());
                returnRecords.add(borrowMap);
            }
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
