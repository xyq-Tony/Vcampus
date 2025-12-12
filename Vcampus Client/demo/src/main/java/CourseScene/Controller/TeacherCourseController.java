package CourseScene.Controller;

import CourseScene.Service.TeacherCourseService;
import common.Entity.courseEntity.Course;
import common.Entity.courseEntity.CourseSchedule;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * 教师课程控制器
 * <p>
 * 该控制器负责教师端的课程管理功能，包括：
 * <ul>
 *     <li>显示教师个人课程</li>
 *     <li>课程申请与表单校验</li>
 *     <li>搜索、刷新、查看课程详情</li>
 *     <li>课程表格初始化与渲染（含操作按钮）</li>
 * </ul>
 */
public class TeacherCourseController implements Initializable {

    private static final Logger logger = LoggerFactory.getLogger(TeacherCourseController.class);

    /**
     * 教师课程服务，用于与后端交互
     */
    private final TeacherCourseService teacherCourseService = TeacherCourseService.getInstance();

    /**
     * 当前登录教师 ID
     */
    private Long currentTeacherId;

    /**
     * 当前登录教师姓名
     */
    private String currentTeacherName;

    // ==================== FXML 注入组件 ====================

    @FXML private Label welcomeLabel;
    @FXML private TextField searchField;
    @FXML private TabPane mainTabPane;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    // 申请课程表单字段
    @FXML private TextField courseCodeField;
    @FXML private TextField courseNameField;
    @FXML private TextField creditField;
    @FXML private TextField capacityField;
    @FXML private TextField weekStartField;
    @FXML private TextField weekEndField;
    @FXML private TextField classPeriodField;
    @FXML private TextField semesterField;
    @FXML private TextArea descriptionArea;

    // 我的课程表格
    @FXML private TableView<Course> myCourseTable;

    // ==================== 数据集合 ====================

    /**
     * 教师个人课程列表
     */
    private ObservableList<Course> myCourses = FXCollections.observableArrayList();

    /**
     * 存储课程 ID 与时间安排信息的映射
     */
    private Map<Long, String> courseSchedulesMap = new HashMap<>();

    /**
     * 初始化方法
     *
     * @param location  FXML 文件的位置
     * @param resources 资源对象
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        currentTeacherId = teacherCourseService.getClientService().getClientThread().getCurrentSession().getUserId();
        currentTeacherName = teacherCourseService.getClientService().getClientThread().getCurrentSession().getUsername();
        welcomeLabel.setText("欢迎, 教师 " + currentTeacherId + " " + currentTeacherName);

        // 初始化课程表格
        initializeTable();

        // 禁止表格列移动
        for (TableColumn<Course, ?> column : myCourseTable.getColumns()) {
            column.setReorderable(false);
        }

        // 加载课程数据
        loadMyCourses();
    }

    /**
     * 初始化课程表格
     * <p>
     * 包括：
     * <ul>
     *     <li>是否通过列</li>
     *     <li>课程时间列</li>
     *     <li>操作列（编辑、查看按钮）</li>
     * </ul>
     */
    private void initializeTable() {
        ObservableList<TableColumn<Course, ?>> columns = myCourseTable.getColumns();

        // 设置“是否通过”列
        TableColumn<Course, Integer> approvalColumn = (TableColumn<Course, Integer>) columns.get(7);
        approvalColumn.setCellFactory(column -> new TableCell<Course, Integer>() {
            @Override
            protected void updateItem(Integer status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status == 1 ? "是" : "否");
                }
            }
        });

        // 设置“课程时间”列
        TableColumn<Course, Integer> timeColumn = (TableColumn<Course, Integer>) columns.get(8);
        timeColumn.setCellFactory(column -> new TableCell<Course, Integer>() {
            @Override
            protected void updateItem(Integer weekStart, boolean empty) {
                super.updateItem(weekStart, empty);
                if (empty || weekStart == null) {
                    setText(null);
                } else {
                    Course course = getTableView().getItems().get(getIndex());
                    if (course.getStatus() == 1) {
                        String scheduleInfo = courseSchedulesMap.get(course.getId());
                        if (scheduleInfo != null && !scheduleInfo.isEmpty()) {
                            setText(scheduleInfo);
                        } else {
                            setText(String.format("第%d-%d周 第%d节",
                                    course.getWeekStart(),
                                    course.getWeekEnd(),
                                    course.getClassPeriod()));
                        }
                    } else {
                        setText("未通过审核");
                    }
                }
            }
        });

        // 初始化操作列（编辑、查看）
        TableColumn<Course, Void> actionColumn = (TableColumn<Course, Void>) columns.get(9);
        actionColumn.setCellFactory(column -> new TableCell<Course, Void>() {
            private final Button editButton = new Button("编辑");
            private final Button viewButton = new Button("查看");
            private final HBox buttonBox = new HBox(5, editButton, viewButton);

            {
                editButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
                viewButton.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");

                editButton.setOnAction(event -> {
                    Course course = getTableView().getItems().get(getIndex());
                    editCourse(course);
                });

                viewButton.setOnAction(event -> {
                    Course course = getTableView().getItems().get(getIndex());
                    viewCourseDetails(course);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Course course = getTableView().getItems().get(getIndex());
                    if (course.getStatus() == 1) {
                        editButton.setDisable(true);
                        editButton.setTooltip(new Tooltip("已审核通过的课程不可编辑"));
                    } else {
                        editButton.setDisable(false);
                        editButton.setTooltip(null);
                    }
                    setGraphic(buttonBox);
                }
            }
        });
    }

    // ==================== 事件处理 ====================

    /**
     * 显示课程申请页面
     */
    @FXML
    private void handleShowApplyCourse(ActionEvent event) {
        mainTabPane.getSelectionModel().select(0);
    }

    /**
     * 显示“我的课程”页面并加载数据
     */
    @FXML
    private void handleShowMyCourses(ActionEvent event) {
        mainTabPane.getSelectionModel().select(1);
        loadMyCourses();
    }

    /**
     * 刷新数据
     */
    @FXML
    private void handleRefreshData(ActionEvent event) {
        if (mainTabPane.getSelectionModel().getSelectedIndex() == 1) {
            loadMyCourses();
        }
        showAlert(Alert.AlertType.INFORMATION, "刷新完成", "数据已刷新");
    }

    /**
     * 搜索课程
     */
    @FXML
    private void handleSearch(ActionEvent event) {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "搜索提示", "请输入搜索关键词");
            return;
        }

        setLoading(true, "搜索中...");

        new Thread(() -> {
            try {
                Response<List<Course>> response = teacherCourseService.findCoursesByTeacher(keyword);

                Platform.runLater(() -> {
                    setLoading(false, "搜索完成");
                    if (response.isSuccess()) {
                        myCourses.setAll(response.getData());
                        myCourseTable.setItems(myCourses);
                        loadCourseSchedules(response.getData());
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
     * 清空搜索并恢复课程列表
     */
    @FXML
    private void handleClearSearch(ActionEvent event) {
        searchField.clear();
        loadMyCourses();
    }

    /**
     * 提交课程申请
     */
    @FXML
    private void handleApplyCourse(ActionEvent event) {
        if (!validateForm()) {
            return;
        }

        Course course = new Course();
        course.setCourseCode(courseCodeField.getText().trim());
        course.setCourseName(courseNameField.getText().trim());
        course.setTeacherId(currentTeacherId);
        course.setCredit(Integer.parseInt(creditField.getText().trim()));
        course.setMaxCapacity(Integer.parseInt(capacityField.getText().trim()));
        course.setClassPeriod(Integer.parseInt(classPeriodField.getText().trim()));
        course.setWeekStart(Integer.parseInt(weekStartField.getText().trim()));
        course.setWeekEnd(Integer.parseInt(weekEndField.getText().trim()));
        course.setSemester(semesterField.getText().trim());
        course.setDescription(descriptionArea.getText().trim());
        course.setStatus(0);
        course.setCurrentEnrollment(0);
        course.setIsDeleted(0);

        setLoading(true, "提交申请中...");

        new Thread(() -> {
            try {
                Response<Boolean> response = teacherCourseService.applyCourse(course);

                Platform.runLater(() -> {
                    setLoading(false, "提交完成");
                    if (response.isSuccess() && response.getData()) {
                        showAlert(Alert.AlertType.INFORMATION, "申请成功", "课程申请已提交，等待审核");
                        handleResetForm(null);
                    } else {
                        showAlert(Alert.AlertType.ERROR, "申请失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("申请课程失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "申请失败");
                    showAlert(Alert.AlertType.ERROR, "申请失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 重置课程申请表单
     */
    @FXML
    private void handleResetForm(ActionEvent event) {
        courseCodeField.clear();
        courseNameField.clear();
        creditField.clear();
        capacityField.clear();
        weekStartField.clear();
        weekEndField.clear();
        classPeriodField.clear();
        semesterField.clear();
        descriptionArea.clear();
    }

    // ==================== 数据加载方法 ====================

    /**
     * 加载当前教师的课程列表
     * <p>通过调用 {@link TeacherCourseService#findMyCourses(String)} 获取当前教师名下的课程，
     * 并刷新 {@link #myCourseTable} 的显示。</p>
     */
    private void loadMyCourses() {
        setLoading(true, "加载我的课程...");

        new Thread(() -> {
            try {
                Response<List<Course>> response = teacherCourseService.findMyCourses(currentTeacherName);

                Platform.runLater(() -> {
                    setLoading(false, "加载完成");
                    if (response.isSuccess()) {
                        myCourses.setAll(response.getData());
                        myCourseTable.setItems(myCourses);

                        // 加载课程时间信息
                        loadCourseSchedules(response.getData());
                    } else {
                        showAlert(Alert.AlertType.ERROR, "加载失败", response.getMsg());
                    }
                });
            } catch (Exception e) {
                logger.error("加载我的课程失败", e);
                Platform.runLater(() -> {
                    setLoading(false, "加载失败");
                    showAlert(Alert.AlertType.ERROR, "加载失败", "发生错误: " + e.getMessage());
                });
            }
        }).start();
    }

    /**
     * 加载课程时间信息
     *
     * @param courses 教师的课程列表
     */
    private void loadCourseSchedules(List<Course> courses) {
        new Thread(() -> {
            try {
                // 清空之前的课程时间映射
                courseSchedulesMap.clear();

                for (Course course : courses) {
                    // 只为已审核通过的课程查询时间安排
                    if (course.getStatus() == 1) {
                        Response<List<CourseSchedule>> scheduleResponse =
                                teacherCourseService.findCourseSchedule(course.getId());

                        if (scheduleResponse.isSuccess() && scheduleResponse.getData() != null &&
                                !scheduleResponse.getData().isEmpty()) {
                            // 格式化课程时间信息
                            StringBuilder scheduleInfo = new StringBuilder();
                            for (CourseSchedule schedule : scheduleResponse.getData()) {
                                if (scheduleInfo.length() > 0) {
                                    scheduleInfo.append("; ");
                                }
                                scheduleInfo.append(String.format("第%d-%d周 第%d节 - 第%d节",
                                        course.getWeekStart(),
                                        course.getWeekEnd(),
                                        schedule.getStartTime(),
                                        schedule.getEndTime()
                                ));
                            }

                            // 将格式化后的时间信息存入映射
                            courseSchedulesMap.put(course.getId(), scheduleInfo.toString());
                        }
                    }
                }

                // 刷新表格以显示课程时间
                Platform.runLater(myCourseTable::refresh);
            } catch (Exception e) {
                logger.error("加载课程时间信息失败", e);
            }
        }).start();
    }

    // ==================== 业务操作方法 ====================

    /**
     * 编辑课程
     *
     * @param course 待编辑的课程
     */
    private void editCourse(Course course) {
        // 打开编辑课程对话框
        showEditCourseDialog(course);
    }

    /**
     * 查看课程详情
     *
     * @param course 待查看的课程
     */
    private void viewCourseDetails(Course course) {
        showCourseDetailsDialog(course);
    }

    /**
     * 打开编辑课程对话框
     *
     * @param course 待编辑的课程
     */
    private void showEditCourseDialog(Course course) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("编辑课程");
        alert.setHeaderText("编辑课程功能");
        alert.setContentText("这里将实现编辑课程的功能");
        alert.showAndWait();
    }

    /**
     * 显示课程详细信息
     *
     * @param course 课程对象
     */
    private void showCourseDetailsDialog(Course course) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("课程详情");
        alert.setHeaderText(course.getCourseName() + " (" + course.getCourseCode() + ")");

        // 获取课程时间信息
        String scheduleInfo = courseSchedulesMap.get(course.getId());
        if (scheduleInfo == null) {
            scheduleInfo = String.format("第%d-%d周 第%d节",
                    course.getWeekStart(), course.getWeekEnd(), course.getClassPeriod());
        }

        String content = "教师ID: " + course.getTeacherId() + "\n" +
                "学分: " + course.getCredit() + "\n" +
                "容量: " + course.getMaxCapacity() + "\n" +
                "当前人数: " + course.getCurrentEnrollment() + "\n" +
                "学期: " + course.getSemester() + "\n" +
                "状态: " + (course.getStatus() == 1 ? "已审核" : "待审核") + "\n" +
                "课程时间: " + scheduleInfo + "\n" +
                "描述: " + course.getDescription();

        alert.setContentText(content);
        alert.showAndWait();
    }

    // ==================== 辅助方法 ====================

    /**
     * 验证申请课程表单
     *
     * @return 表单是否通过验证
     */
    private boolean validateForm() {
        // 验证课程代码
        if (courseCodeField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入课程代码");
            courseCodeField.requestFocus();
            return false;
        }

        // 验证课程名称
        if (courseNameField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入课程名称");
            courseNameField.requestFocus();
            return false;
        }

        // 验证学分
        try {
            int credit = Integer.parseInt(creditField.getText().trim());
            if (credit <= 0) {
                showAlert(Alert.AlertType.WARNING, "验证失败", "学分必须大于0");
                creditField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入有效的学分");
            creditField.requestFocus();
            return false;
        }

        // 验证容量
        try {
            int capacity = Integer.parseInt(capacityField.getText().trim());
            if (capacity <= 0) {
                showAlert(Alert.AlertType.WARNING, "验证失败", "容量必须大于0");
                capacityField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入有效的容量");
            capacityField.requestFocus();
            return false;
        }

        // 验证起始周和结束周
        try {
            int weekStart = Integer.parseInt(weekStartField.getText().trim());
            int weekEnd = Integer.parseInt(weekEndField.getText().trim());

            if (weekStart <= 0 || weekEnd <= 0) {
                showAlert(Alert.AlertType.WARNING, "验证失败", "周数必须大于0");
                weekStartField.requestFocus();
                return false;
            }

            if (weekStart > weekEnd) {
                showAlert(Alert.AlertType.WARNING, "验证失败", "起始周不能大于结束周");
                weekStartField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入有效的周数");
            weekStartField.requestFocus();
            return false;
        }

        // 验证节次
        try {
            int classPeriod = Integer.parseInt(classPeriodField.getText().trim());
            if (classPeriod <= 0) {
                showAlert(Alert.AlertType.WARNING, "验证失败", "节次必须大于0");
                classPeriodField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入有效的节次");
            classPeriodField.requestFocus();
            return false;
        }

        // 验证学期
        if (semesterField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "验证失败", "请输入学期");
            semesterField.requestFocus();
            return false;
        }

        return true;
    }

    /**
     * 设置加载状态
     *
     * @param loading 是否正在加载
     * @param message 状态消息
     */
    private void setLoading(boolean loading, String message) {
        loadingIndicator.setVisible(loading);
        statusLabel.setText(message);
    }

    /**
     * 显示提示框
     *
     * @param type    提示类型
     * @param title   提示标题
     * @param content 提示内容
     */
    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
