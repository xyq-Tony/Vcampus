package CourseScene.Controller;

import CourseScene.Service.StudentCourseService;
import common.Entity.courseEntity.Course;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 学生课程控制器
 * <p>
 * 负责管理学生的课程相关操作，包括：
 * <ul>
 *     <li>展示可选课程与已选课程</li>
 *     <li>课程搜索（按名称、代码、教师）</li>
 *     <li>执行选课与退课操作</li>
 *     <li>显示教师姓名（通过 teacherNameCache 缓存实现）</li>
 *     <li>异步获取数据并在 JavaFX UI 线程更新</li>
 * </ul>
 */
public class StudentCourseController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(StudentCourseController.class);

    /**
     * 服务层单例对象，用于与后端交互
     */
    private final StudentCourseService studentCourseService = StudentCourseService.getInstance();

    /**
     * 当前登录学生的 ID
     */
    private Long currentStudentId;

    /**
     * 当前登录学生的姓名
     */
    private String currentStudentName;

    /**
     * 教师 ID 到教师姓名的缓存映射，避免重复请求
     */
    private Map<Long, String> teacherNameCache = new HashMap<>();

    // ==================== FXML 注入的 UI 控件 ====================

    @FXML
    private Label welcomeLabel;

    @FXML
    private TextField searchField;

    @FXML
    private TabPane mainTabPane;

    @FXML
    private TableView<Course> availableCourseTable;   // 可选课程表

    @FXML
    private TableView<Course> selectedCourseTable;    // 已选课程表

    @FXML
    private ComboBox<String> searchType;

    @FXML
    private TableColumn<Course, String> codeColumn;     // 课程代码列

    @FXML
    private TableColumn<Course, String> nameColumn;     // 课程名称列

    @FXML
    private TableColumn<Course, String> teacherColumn;  // 教师姓名列

    @FXML
    private TableColumn<Course, Integer> creditColumn;  // 学分列

    @FXML
    private TableColumn<Course, String> capacityColumn; // 课程容量列（当前/总数）

    @FXML
    private TableColumn<Course, Void> actionColumn;     // 操作列（选课按钮）

    @FXML
    private TableColumn<Course, Void> dropActionColumn; // 操作列（退课按钮）

    @FXML
    private Label statusLabel;                          // 状态提示文本

    @FXML
    private ProgressIndicator loadingIndicator;         // 加载指示器

    // ==================== 课程数据集合 ====================

    /**
     * 可选课程数据集合
     */
    private ObservableList<Course> availableCourses = FXCollections.observableArrayList();

    /**
     * 已选课程数据集合
     */
    private ObservableList<Course> selectedCourses = FXCollections.observableArrayList();

    /**
     * 初始化方法，在 FXML 界面加载完成后调用。
     *
     * @param location  FXML 文件的位置
     * @param resources 资源对象
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // 初始化搜索类型下拉框
        searchType.setItems(FXCollections.observableArrayList(
                "按名称",
                "按代码",
                "按教师"
        ));
        searchType.getSelectionModel().selectFirst();

        // 禁止表格列拖动调整（保持布局一致）
        availableCourseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        selectedCourseTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // 初始化表格列配置
        initializeTableColumns();

        // 获取当前登录学生信息（从 Session 中获取）
        currentStudentId = studentCourseService.getClientService().getClientThread().getCurrentSession().getUserId();
        currentStudentName = studentCourseService.getClientService().getClientThread().getCurrentSession().getUsername();
        welcomeLabel.setText("欢迎, 学生 " + currentStudentName + " " + currentStudentId);

        // 加载课程数据
        loadAvailableCourses();
        loadSelectedCourses();
    }

    /**
     * 初始化表格列配置（包括可选课程和已选课程表格的列绑定与按钮设置）
     * <p>
     * 配置逻辑包括：
     * <ul>
     *     <li>课程代码、名称、学分列的绑定</li>
     *     <li>教师姓名列显示（通过缓存获取）</li>
     *     <li>课程容量列显示（当前/总数）</li>
     *     <li>操作列按钮（选课/退课）</li>
     * </ul>
     */
    private void initializeTableColumns() {
        // --- 可选课程表格 ---
        codeColumn.setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("courseName"));
        // 教师列：实际显示教师姓名（通过缓存获取），若缓存无则显示教师ID
        teacherColumn.setCellValueFactory(cellData -> null); // 占位，不直接绑定属性
        teacherColumn.setCellFactory(column -> new TableCell<Course, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    Course course = getTableRow().getItem();
                    Long teacherId = course.getTeacherId();
                    String teacherName = teacherNameCache.get(teacherId);
                    setText(teacherName != null ? teacherName : "教师ID: " + teacherId);
                }
            }
        });

        creditColumn.setCellValueFactory(new PropertyValueFactory<>("credit"));

        // 课程容量列：显示 "已选/总容量"
        capacityColumn.setCellFactory(column -> new TableCell<Course, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    Course course = getTableRow().getItem();
                    setText(course.getCurrentEnrollment() + "/" + course.getMaxCapacity());
                }
            }
        });

        // 操作列：选课按钮
        actionColumn.setCellFactory(column -> new TableCell<Course, Void>() {
            private final Button selectButton = new Button("选课");

            {
                selectButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                selectButton.setOnAction(event -> {
                    Course course = getTableView().getItems().get(getIndex());
                    enrollCourse(course.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Course course = getTableView().getItems().get(getIndex());
                    // 判断课程是否已满
                    if (course.getCurrentEnrollment() >= course.getMaxCapacity()) {
                        selectButton.setText("已满");
                        selectButton.setDisable(true);
                        selectButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                    } else {
                        selectButton.setText("选课");
                        selectButton.setDisable(false);
                        selectButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                    }
                    setGraphic(selectButton);
                }
            }
        });

        // --- 已选课程表格 ---
        selectedCourseTable.getColumns().get(0).setCellValueFactory(new PropertyValueFactory<>("courseCode"));
        selectedCourseTable.getColumns().get(1).setCellValueFactory(new PropertyValueFactory<>("courseName"));

        // 教师列（已选课程）：逻辑同上
        @SuppressWarnings("unchecked")
        TableColumn<Course, String> selectedTeacherColumn =
                (TableColumn<Course, String>) selectedCourseTable.getColumns().get(2);
        selectedTeacherColumn.setCellValueFactory(cellData -> null);
        selectedTeacherColumn.setCellFactory(column -> new TableCell<Course, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setText(null);
                } else {
                    Course course = getTableRow().getItem();
                    Long teacherId = course.getTeacherId();
                    String teacherName = teacherNameCache.get(teacherId);
                    setText(teacherName != null ? teacherName : "教师ID: " + teacherId);
                }
            }
        });

        selectedCourseTable.getColumns().get(3).setCellValueFactory(new PropertyValueFactory<>("credit"));

        // 操作列：退课按钮
        dropActionColumn.setCellFactory(column -> new TableCell<Course, Void>() {
            private final Button dropButton = new Button("退课");

            {
                dropButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                dropButton.setOnAction(event -> {
                    Course course = getTableView().getItems().get(getIndex());
                    dropCourse(course.getId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : dropButton);
            }
        });
    }

    /**
     * 批量获取教师姓名并更新缓存。
     * <p>
     * 若缓存中没有该教师 ID，则调用后端接口获取，并刷新表格显示。
     *
     * @param courses 课程列表
     */
    private void fetchTeacherNames(List<Course> courses) {
        if (courses == null || courses.isEmpty()) return;

        List<Long> teacherIds = courses.stream()
                .map(Course::getTeacherId)
                .distinct()
                .filter(teacherId -> !teacherNameCache.containsKey(teacherId))
                .collect(Collectors.toList());

        if (teacherIds.isEmpty()) return;

        new Thread(() -> {
            try {
                Response<Map<Long, String>> response =
                        studentCourseService.findTeacherNamesByTeacherId(teacherIds);
                if (response.isSuccess() && response.getData() != null) {
                    teacherNameCache.putAll(response.getData());
                    Platform.runLater(() -> {
                        availableCourseTable.refresh();
                        selectedCourseTable.refresh();
                    });
                }
            } catch (Exception e) {
                logger.error("批量获取教师姓名失败", e);
            }
        }).start();
    }

    // ================= 搜索相关 =================

    /**
     * 搜索课程（按名称、代码或教师）。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleSearch(ActionEvent event) {
        String keyword = searchField.getText().trim();
        String type = searchType.getValue();

        if (keyword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "搜索提示", "请输入搜索关键词");
            return;
        }

        setLoading(true, "搜索中...");

        new Thread(() -> {
            try {
                Response<List<Course>> response;
                switch (type) {
                    case "按名称":
                        response = studentCourseService.findByName(keyword);
                        break;
                    case "按代码":
                        response = studentCourseService.findByCode(keyword);
                        break;
                    case "按教师":
                        response = studentCourseService.findCoursesByTeacher(keyword);
                        break;
                    default:
                        response = studentCourseService.findByName(keyword);
                }

                Platform.runLater(() -> {
                    setLoading(false, "搜索完成");
                    if (response.isSuccess()) {
                        availableCourses.setAll(response.getData());
                        availableCourseTable.setItems(availableCourses);
                        fetchTeacherNames(response.getData());
                        showAlert(Alert.AlertType.INFORMATION, "搜索完成",
                                "找到 " + response.getData().size() + " 门课程");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "搜索失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("搜索课程失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "搜索失败");
                    showAlert(Alert.AlertType.ERROR, "搜索失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 清空搜索输入框并恢复全部课程。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleClearSearch(ActionEvent event) {
        searchField.clear();
        loadAvailableCourses();
    }

    /**
     * 切换到“可选课程”标签并加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowAvailableCourses(ActionEvent event) {
        mainTabPane.getSelectionModel().select(0);
        loadAvailableCourses();
    }

    /**
     * 切换到“已选课程”标签并加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowSelectedCourses(ActionEvent event) {
        mainTabPane.getSelectionModel().select(1);
        loadSelectedCourses();
    }

    /**
     * 刷新所有数据（可选课程和已选课程）。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleRefreshData(ActionEvent event) {
        loadAvailableCourses();
        loadSelectedCourses();
        showAlert(Alert.AlertType.INFORMATION, "刷新完成", "数据已刷新");
    }

    // ================= 数据加载 =================

    /**
     * 加载可选课程（异步获取，完成后更新 UI）。
     */
    private void loadAvailableCourses() {
        setLoading(true, "加载可选课程...");
        new Thread(() -> {
            try {
                Response<List<Course>> response = studentCourseService.findAll();
                Platform.runLater(() -> {
                    setLoading(false, "加载完成");
                    if (response.isSuccess()) {
                        availableCourses.setAll(response.getData());
                        availableCourseTable.setItems(availableCourses);
                        fetchTeacherNames(response.getData());
                    } else {
                        showAlert(Alert.AlertType.ERROR, "加载失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("加载可选课程失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "加载失败");
                    showAlert(Alert.AlertType.ERROR, "加载失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 加载已选课程（异步获取，完成后更新 UI）。
     */
    private void loadSelectedCourses() {
        setLoading(true, "加载已选课程...");
        new Thread(() -> {
            try {
                Response<List<Course>> response =
                        studentCourseService.findSelectedCourses(currentStudentId);
                Platform.runLater(() -> {
                    setLoading(false, "加载完成");
                    if (response.isSuccess()) {
                        selectedCourses.setAll(response.getData());
                        selectedCourseTable.setItems(selectedCourses);
                        fetchTeacherNames(response.getData());
                    } else {
                        showAlert(Alert.AlertType.ERROR, "加载失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("加载已选课程失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "加载失败");
                    showAlert(Alert.AlertType.ERROR, "加载失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    // ================= 选课 / 退课 =================

    /**
     * 执行选课操作。
     *
     * @param courseId 课程 ID
     */
    private void enrollCourse(Long courseId) {
        setLoading(true, "选课中...");
        new Thread(() -> {
            try {
                Response<Boolean> response =
                        studentCourseService.enrollStudent(courseId, currentStudentId);
                Platform.runLater(() -> {
                    setLoading(false, "选课完成");
                    if (response.isSuccess() && response.getData()) {
                        showAlert(Alert.AlertType.INFORMATION, "选课成功", "选课操作成功");
                        loadAvailableCourses();
                        loadSelectedCourses();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "选课失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("选课失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "选课失败");
                    showAlert(Alert.AlertType.ERROR, "选课失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 执行退课操作。
     *
     * @param courseId 课程 ID
     */
    private void dropCourse(Long courseId) {
        setLoading(true, "退课中...");
        new Thread(() -> {
            try {
                Response<Boolean> response =
                        studentCourseService.dropStudent(courseId, currentStudentId);
                Platform.runLater(() -> {
                    setLoading(false, "退课完成");
                    if (response.isSuccess() && response.getData()) {
                        showAlert(Alert.AlertType.INFORMATION, "退课成功", "退课操作成功");
                        loadAvailableCourses();
                        loadSelectedCourses();
                    } else {
                        showAlert(Alert.AlertType.ERROR, "退课失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("退课失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "退课失败");
                    showAlert(Alert.AlertType.ERROR, "退课失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    // ================= 辅助方法 =================

    /**
     * 设置加载状态与提示信息。
     *
     * @param loading 是否正在加载
     * @param message 状态提示文本
     */
    private void setLoading(boolean loading, String message) {
        loadingIndicator.setVisible(loading);
        statusLabel.setText(message);
    }

    /**
     * 显示提示框。
     *
     * @param type    提示框类型
     * @param title   标题
     * @param content 内容
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
