package StuStatusScene.Controller;

import LoginMainScene.Service.LoginResponseService;
import common.Entity.Student;
import common.network.Response;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import static StuStatusScene.Service.ShowAllStuStatusService.*;

/**
 * 控制器类，用于显示系统中所有学生的学籍信息。
 * 提供学生信息的分页显示、搜索和双击修改功能。
 */
public class ShowAllStuStatusController {

    /** 搜索输入框 */
    @FXML private TextField searchField;

    /** 搜索按钮 */
    @FXML private Button searchButton;

    /** 学生信息表格 */
    @FXML private TableView<Student> studentTable;

    /** 姓名列 */
    @FXML private TableColumn<Student, String> colName;

    /** 学号列 */
    @FXML private TableColumn<Student, String> colId;

    /** 学院列 */
    @FXML private TableColumn<Student, String> colCollege;

    /** 电话列 */
    @FXML private TableColumn<Student, String> colPhone;

    /** 分页控件 */
    @FXML private Pagination pagination;

    /** 每页显示的行数 */
    private final int ROWS_PER_PAGE = 10;

    /** 所有学生数据 */
    private ObservableList<Student> allStudents = FXCollections.observableArrayList();

    /** 搜索过滤后的学生数据 */
    private ObservableList<Student> filteredStudents = FXCollections.observableArrayList();

    /** 登录响应服务实例 */
    private static final LoginResponseService loginResponseService = LoginResponseService.getInstance();

    /**
     * 初始化控制器，设置表格列绑定、加载数据、分页、搜索及双击事件。
     */
    @FXML
    public void initialize() {
        // 表格绑定
        colName.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getRealName()));
        colId.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getStudent_id()));
        colCollege.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getCollege()));
        colPhone.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(cell.getValue().getPhone()));

        // 从后端获取学生信息
        loadStudentsFromServer();

        // 初始化分页
        initPagination();

        // 查找按钮
        searchButton.setOnAction(e -> handleSearch());

        // 双击进入修改页面
        studentTable.setOnMouseClicked(this::handleDoubleClick);
    }

    /**
     * 从服务器加载所有学生信息，并填充到表格数据集合。
     */
    private void loadStudentsFromServer() {
        Response<?> response = ShowAllStuStatus();
        Response<List<Student>> StuListResponse = loginResponseService.parseListResponse(response, Student.class);
        if (response != null && response.getData() != null) {
            List<Student> studentList = StuListResponse.getData();
            if (studentList != null) {
                allStudents.setAll(studentList);
                filteredStudents.setAll(studentList);
            }
        }
    }

    /**
     * 初始化分页控件，并为每页创建表格内容。
     */
    private void initPagination() {
        int pageCount = (int) Math.ceil((double) filteredStudents.size() / ROWS_PER_PAGE);
        pagination.setPageCount(Math.max(pageCount, 1));
        pagination.setPageFactory(this::createPage);
    }

    /**
     * 根据页码创建当前页表格内容。
     * @param pageIndex 页码索引
     * @return 当前页的表格
     */
    private TableView<Student> createPage(int pageIndex) {
        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, filteredStudents.size());
        studentTable.setItems(FXCollections.observableArrayList(filteredStudents.subList(fromIndex, toIndex)));
        return studentTable;
    }

    /**
     * 处理搜索按钮点击事件，根据学号关键字过滤学生数据。
     */
    private void handleSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            filteredStudents.setAll(allStudents);
        } else {
            List<Student> result = allStudents.stream()
                    .filter(s -> s.getStudent_id() != null && s.getStudent_id().contains(keyword))
                    .collect(Collectors.toList());
            filteredStudents.setAll(result);
        }
        initPagination();
    }

    /**
     * 处理表格双击事件，双击学生行时打开学籍更新窗口。
     * @param event 鼠标事件
     */
    private void handleDoubleClick(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Student selected = studentTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/StuStatusScene/FXML/UpdateStuStatusScene.fxml"));
                    Parent root = loader.load();
                    UpdateStuStatusController controller = loader.getController();
                    controller.initializeData(selected);

                    Stage stage = new Stage();
                    stage.setScene(new Scene(root));
                    stage.setTitle("学籍更新");
                    stage.show();
                } catch (IOException e) {
                    e.printStackTrace();
                    new Alert(Alert.AlertType.ERROR, "加载学籍更新页面失败！").showAndWait();
                }
            }
        }
    }
}
