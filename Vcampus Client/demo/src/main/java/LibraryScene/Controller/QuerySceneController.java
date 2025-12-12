package LibraryScene.Controller;

import LibraryScene.LibraryClientService;
import MainScene.MainSceneController;
import common.Entity.Session;
import common.Entity.libraryEntity.Book;
import common.network.Response;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 图书查询场景控制器。
 *
 * <p>提供多条件搜索、搜索结果展示、详情跳转、管理员入口及个人图书馆入口。</p>
 */
public class QuerySceneController {
    private static final Logger logger = LoggerFactory.getLogger(QuerySceneController.class);
    private MainSceneController mainController;

    private Long currentUserId;

    @FXML private ComboBox<String> searchTypeComboBox;
    @FXML private TextField searchField;
    @FXML private Button searchButton;
    @FXML private TableView<Map<String, Object>> searchResultTable;
    @FXML private TableColumn<Map<String, Object>, String> titleColumn;
    @FXML private TableColumn<Map<String, Object>, Integer> availableColumn;
    @FXML private TableColumn<Map<String, Object>, Integer> stockColumn;
    @FXML private TableColumn<Map<String, Object>, String> authorColumn;
    @FXML private TableColumn<Map<String, Object>, String> publisherColumn;
    @FXML private TableColumn<Map<String, Object>, String> isbnColumn;
    @FXML private TableColumn<Map<String, Object>, String> categoryColumn;
    @FXML private Button myLibraryButton;
    @FXML private Button adminButton;

    private final LibraryClientService libraryClientService = LibraryClientService.getInstance();
    private final ObservableList<Map<String, Object>> searchResultList = FXCollections.observableArrayList();

    /**
     * JavaFX 初始化回调。
     *
     * <p>完成表格列绑定、按钮事件注册、获取当前用户 ID。</p>
     */
    @FXML
    public void initialize() {

        currentUserId=libraryClientService.getClientService().getClientThread().getCurrentSession().getUserId();
        // 正确绑定表格列
        titleColumn.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("title")));
        availableColumn.setCellValueFactory(c->new javafx.beans.property.SimpleIntegerProperty((Integer)c.getValue().get("available")).asObject());
        stockColumn.setCellValueFactory(c->new javafx.beans.property.SimpleIntegerProperty((Integer)c.getValue().get("stock")).asObject());
        authorColumn.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("author")));
        publisherColumn.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("publisher")));
        isbnColumn.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("isbn")));
        categoryColumn.setCellValueFactory(c->new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("category")));
        searchResultTable.setItems(searchResultList);

        // 按钮事件
        searchButton.setOnAction(e -> handleSearch());
        adminButton.setOnAction(e -> handleAdminButton());
        myLibraryButton.setOnAction(e -> handleMyLibraryButton());

    }

    @FXML
    private void handleTableRowClick(MouseEvent event) {
        if (event.getClickCount() == 1) { // 单击事件
            Map<String, Object> selected = searchResultTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showBookDetailDialog((String) selected.get("isbn"));   // 传 isbn
            }
        }
    }
    /**
     * 打开图书详情子场景。
     *
     * @param isbn 图书 ISBN
     */
    private void showBookDetailDialog(String isbn) {
        try {
            // 加载详情页面
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/DetailScene.fxml"));
            Node myLibraryPage = loader.load();

            if (mainController != null) {
                mainController.setContent(myLibraryPage);
            }
            DetailSceneController controller = loader.getController();
            Map<String, Object> param = Map.of("isbn", isbn);
            controller.setBookData(param);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载图书详情页面: " + e.getMessage());
        }
    }

    /**
     * 搜索图书并刷新表格。
     */
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        String searchType = searchTypeComboBox.getValue();

        if(keyword.isEmpty()){
            showAlert("提示","请输入搜索关键字");
            return;
        }

        // 转换搜索类型
        String convertedSearchType = convertSearchType(searchType);

        // 调用service
        Response<?> response = libraryClientService.searchBooksByField(keyword, convertedSearchType);

        if(!response.isSuccess()){
            showAlert("失败","载入图书失败: " + response.getMsg());
            return;
        }

        List<Book> searchResults=(List<Book>) response.getData();

        searchResultTable.getItems().clear();

        if(searchResults.isEmpty()|| searchResults==null){
            showAlert("提示","未找到相关图书");
        }else{
            for(Book book:searchResults){
                Map<String,Object> map = new HashMap<>();
                map.put("title",book.getTitle());
                map.put("available",book.getAvailable());
                map.put("stock",book.getStock());
                map.put("author",book.getAuthor());
                map.put("publisher",book.getPublisher());
                map.put("isbn",book.getIsbn());
                map.put("category",book.getCategory());
                searchResultTable.getItems().add(map);
            }
        }
    }
    /**
     * 将界面下拉框文字转换为服务层枚举。
     *
     * @param uiSearchType 界面显示文字
     * @return 服务层识别字符串
     */
    private String convertSearchType(String uiSearchType) {
        switch (uiSearchType) {
            case "书名": return "title";
            case "作者": return "author";
            case "出版社": return "publisher";
            case "分类": return "category";
            case "ISBN": return "isbn";
            default: return "title";
        }
    }

    /**
     * 管理员按钮：权限校验后打开管理界面。
     */
    private void handleAdminButton() {
        Session session = libraryClientService.getClientService().getClientThread().getCurrentSession();

        // 检查用户是否是管理员
        if(session==null||!session.isLoggedIn()||session.getRole()!=0){
            showAlert("权限不足","您不是管理员，无法访问该功能");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/ManagementScene.fxml"));
            Node adminPage = loader.load();

            if (mainController != null) {
                mainController.setContent(adminPage);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载管理员界面: " + e.getMessage());
        }
    }
    /**
     * 个人图书馆按钮：权限校验后打开个人中心。
     */
    private void handleMyLibraryButton() {
        Session session = libraryClientService.getClientService().getClientThread().getCurrentSession();

        // 检查用户是否已登录
        if(session==null||!session.isLoggedIn()){
            showAlert("未登录","请先登录后再使用该功能");
            return;
        }

        if(session.getRole()==0){
            showAlert("权限错误","管理员账号无法使用该功能，请切换至个人账号");
            return;
        }
        if(session.getRole()==1||session.getRole()==2){
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/MyLibraryScene.fxml"));
                Node myLibraryPage = loader.load();

                if (mainController != null) {
                    mainController.setContent(myLibraryPage);
                }
            } catch (IOException e) {
                e.printStackTrace();
                showAlert("错误", "无法加载我的图书馆: " + e.getMessage());
            }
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

    /**
     * 注入主场景控制器，便于跨场景通信。
     *
     * @param mainSceneController 主场景实例
     */
    public void setMainController(MainSceneController mainSceneController) {
        this.mainController = mainSceneController;
    }
}