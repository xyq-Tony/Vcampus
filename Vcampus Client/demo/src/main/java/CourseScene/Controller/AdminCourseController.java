package CourseScene.Controller;

import CourseScene.Service.AdministratorCourseService;
import common.Entity.courseEntity.Course;
import common.Entity.courseEntity.CourseLocation;
import common.Entity.courseEntity.CourseSchedule;
import common.network.Response;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.*;

/**
 * {@code AdminCourseController} 是管理员端课程管理界面的控制器类。
 * <p>
 * 功能包括：
 * <ul>
 *     <li>教室管理（查询、添加、删除等）</li>
 *     <li>课程管理（查询、刷新、排课等）</li>
 *     <li>搜索课程和教室</li>
 *     <li>执行排课与导出操作</li>
 *     <li>显示和更新界面数据（表格、进度条、状态信息）</li>
 * </ul>
 *
 * <p>该控制器通过 {@link AdministratorCourseService} 与服务层交互，获取或修改后端数据。</p>
 */
public class AdminCourseController implements Initializable {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(AdminCourseController.class);

    /** 管理员课程服务层实例 */
    private final AdministratorCourseService adminCourseService = AdministratorCourseService.getInstance();

    /** 欢迎标签，用于显示管理员信息 */
    @FXML private Label welcomeLabel;
    /** 教室搜索输入框 */
    @FXML private TextField searchField;
    /** 主 TabPane，包含不同的管理选项卡 */
    @FXML private TabPane mainTabPane;
    /** 教室搜索类型下拉框 */
    @FXML private ComboBox<String> searchType;
    /** 状态提示标签 */
    @FXML private Label statusLabel;
    /** 加载进度指示器 */
    @FXML private ProgressIndicator loadingIndicator;
    /** 课程搜索输入框 */
    @FXML private TextField courseSearchField;
    /** 课程搜索类型下拉框 */
    @FXML private ComboBox<String> courseSearchType;
    /** 教室表格 */
    @FXML private TableView<CourseLocation> locationTable;
    /** 排课日志文本框 */
    @FXML private TextArea schedulingLog;
    /** 全校课程表格 */
    @FXML private TableView<Course> allCourseTable;

    /** 教室数据集合 */
    private ObservableList<CourseLocation> locations = FXCollections.observableArrayList();
    /** 课程数据集合 */
    private ObservableList<Course> allCourses = FXCollections.observableArrayList();

    /**
     * 初始化方法，在界面加载时调用。
     * <ul>
     *     <li>初始化下拉框内容</li>
     *     <li>初始化表格列和操作按钮</li>
     *     <li>设置管理员欢迎信息</li>
     *     <li>加载初始教室和课程数据</li>
     * </ul>
     *
     * @param location  FXML 文件的位置
     * @param resources 资源包
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        searchType.setItems(FXCollections.observableArrayList("按教学楼", "按教室号"));
        searchType.getSelectionModel().selectFirst();

        courseSearchType.setItems(FXCollections.observableArrayList("按课程名称", "按课程代码", "按教师"));
        courseSearchType.getSelectionModel().selectFirst();

        initializeTables();
        welcomeLabel.setText("欢迎, 管理员");

        loadAllLocations();
        loadAllCourses();
    }

    /**
     * 初始化表格列和操作列。
     * 包括：
     * <ul>
     *     <li>教室表格的编辑和删除按钮</li>
     *     <li>课程表格的教师、状态、位置、时间列</li>
     *     <li>课程表格的编辑和删除按钮</li>
     * </ul>
     */
    private void initializeTables() {
        TableColumn<CourseLocation, String> buildingCol = new TableColumn<>("教学楼");
        buildingCol.setCellValueFactory(new PropertyValueFactory<>("building"));

        TableColumn<CourseLocation, String> roomCol = new TableColumn<>("教室号");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<CourseLocation, Void> actionCol = new TableColumn<>("操作");
        actionCol.setCellFactory(col -> new TableCell<>() {
            /** 教室编辑按钮 */
            private final Button editBtn = new Button("编辑");
            /** 教室删除按钮 */
            private final Button deleteBtn = new Button("删除");
            {
                editBtn.setOnAction(e -> editLocation(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> deleteLocation(getTableView().getItems().get(getIndex())));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(new HBox(5, editBtn, deleteBtn));
                }
            }
        });

        locationTable.getColumns().setAll(buildingCol, roomCol, actionCol);
        locationTable.setItems(locations);

        TableColumn<Course, String> codeCol = new TableColumn<>("课程代码");
        codeCol.setCellValueFactory(new PropertyValueFactory<>("courseCode"));

        TableColumn<Course, String> nameCol = new TableColumn<>("课程名称");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("courseName"));

        TableColumn<Course, String> teacherCol = new TableColumn<>("授课教师");
        teacherCol.setCellValueFactory(new PropertyValueFactory<>("teacherName"));

        TableColumn<Course, String> statusCol = new TableColumn<>("状态");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Course, String> locationCol = new TableColumn<>("上课地点");
        locationCol.setCellValueFactory(new PropertyValueFactory<>("locationInfo"));

        TableColumn<Course, String> scheduleCol = new TableColumn<>("上课时间");
        scheduleCol.setCellValueFactory(new PropertyValueFactory<>("scheduleInfo"));

        TableColumn<Course, Void> courseActionCol = new TableColumn<>("操作");
        courseActionCol.setCellFactory(col -> new TableCell<>() {
            /** 课程编辑按钮 */
            private final Button editBtn = new Button("编辑");
            /** 课程删除按钮 */
            private final Button deleteBtn = new Button("删除");
            {
                editBtn.setOnAction(e -> editCourse(getTableView().getItems().get(getIndex())));
                deleteBtn.setOnAction(e -> deleteCourse(getTableView().getItems().get(getIndex()).getId()));
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(new HBox(5, editBtn, deleteBtn));
                }
            }
        });

        allCourseTable.getColumns().setAll(codeCol, nameCol, teacherCol, statusCol, locationCol, scheduleCol, courseActionCol);
        allCourseTable.setItems(allCourses);
    }

    /**
     * 切换到教室管理选项卡并加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowLocationManagement(ActionEvent event) {
        mainTabPane.getSelectionModel().select(0);
        loadAllLocations();
    }

    /**
     * 切换到排课选项卡。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowScheduling(ActionEvent event) {
        mainTabPane.getSelectionModel().select(1);
    }

    /**
     * 切换到全校课程选项卡并加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowAllCourses(ActionEvent event) {
        mainTabPane.getSelectionModel().select(2);
        loadAllCourses();
    }

    /**
     * 刷新当前选项卡的数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleRefreshData(ActionEvent event) {
        int index = mainTabPane.getSelectionModel().getSelectedIndex();
        if (index == 0) loadAllLocations();
        else if (index == 2) loadAllCourses();
    }

    /**
     * 显示所有教室。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleShowAllLocations(ActionEvent event) {
        loadAllLocations();
    }

    /**
     * 刷新教室数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleRefreshLocations(ActionEvent event) {
        loadAllLocations();
    }

    /**
     * 按条件搜索教室。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleSearch(ActionEvent event) {
        String type = searchType.getValue();
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadAllLocations();
            return;
        }

        if ("按教学楼".equals(type)) {
            searchLocationsByBuilding(keyword);
        } else if ("按教室号".equals(type)) {
            searchLocationsByRoomNumber(keyword);
        }
    }

    /**
     * 按条件搜索课程。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleCourseSearch(ActionEvent event) {
        String type = courseSearchType.getValue();
        String keyword = courseSearchField.getText().trim();

        if (keyword.isEmpty()) {
            loadAllCourses();
            return;
        }

        switch (type) {
            case "按课程名称" -> searchCoursesByName(keyword);
            case "按课程代码" -> searchCoursesByCode(keyword);
            case "按教师" -> searchCoursesByTeacher(keyword);
        }
    }

    /**
     * 清空教室搜索框并重新加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleClearSearch(ActionEvent event) {
        searchField.clear();
        loadAllLocations();
    }

    /**
     * 清空课程搜索框并重新加载数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleClearCourseSearch(ActionEvent event) {
        courseSearchField.clear();
        loadAllCourses();
    }

    /**
     * 添加教室。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleAddLocation(ActionEvent event) {
        Dialog<CourseLocation> dialog = new Dialog<>();
        dialog.setTitle("添加教室");

        ButtonType addButtonType = new ButtonType("添加", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(addButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField buildingField = new TextField();
        buildingField.setPromptText("教学楼");
        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("教室号");

        grid.add(new Label("教学楼:"), 0, 0);
        grid.add(buildingField, 1, 0);
        grid.add(new Label("教室号:"), 0, 1);
        grid.add(roomNumberField, 1, 1);

        Node addButton = dialog.getDialogPane().lookupButton(addButtonType);
        addButton.setDisable(true);

        buildingField.textProperty().addListener((obs, oldVal, newVal) ->
                validateInput(addButton, buildingField, roomNumberField));
        roomNumberField.textProperty().addListener((obs, oldVal, newVal) ->
                validateInput(addButton, buildingField, roomNumberField));

        dialog.getDialogPane().setContent(grid);

        Platform.runLater(buildingField::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == addButtonType) {
                return new CourseLocation(null, buildingField.getText().trim(), roomNumberField.getText().trim());
            }
            return null;
        });

        Optional<CourseLocation> result = dialog.showAndWait();

        result.ifPresent(location -> {
            Response response = adminCourseService.addLocation(location);
            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "成功", "教室添加成功");
                loadAllLocations();
            } else {
                showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
            }
        });
    }

    /**
     * 验证输入框是否合法。
     *
     * @param addButton 添加按钮节点
     * @param buildingField 教学楼输入框
     * @param roomNumberField 教室号输入框
     */
    private void validateInput(Node addButton, TextField buildingField, TextField roomNumberField) {
        addButton.setDisable(
                buildingField.getText().trim().isEmpty() ||
                        roomNumberField.getText().trim().isEmpty()
        );
    }

    /**
     * 执行自动排课。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleScheduleCourses(ActionEvent event) {
        schedulingLog.clear();
        scheduleCourses();
    }

    /**
     * 导出课程数据。
     *
     * @param event 事件对象
     */
    @FXML
    private void handleExportCourses(ActionEvent event) {
        exportCourses();
    }

    /**
     * 加载所有教室数据。
     * 调用服务层获取教室列表，并更新 {@link #locationTable}。
     */
    private void loadAllLocations() {
        setLoading(true, "正在加载教室...");
        Response response = adminCourseService.getAllLocations();
        Platform.runLater(() -> {
            setLoading(false, "");
            if (response.isSuccess()) {
                locations.setAll((List<CourseLocation>) response.getData());
            } else {
                showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
            }
        });
    }

    /**
     * 加载所有课程数据。
     * 调用服务层获取课程列表，并更新 {@link #allCourseTable}。
     * 同时预加载教师、位置和时间等额外信息。
     */
    private void loadAllCourses() {
        setLoading(true, "正在加载课程...");
        Response response = adminCourseService.getAllCourses();
        Platform.runLater(() -> {
            setLoading(false, "");
            if (response.isSuccess()) {
                allCourses.setAll((List<Course>) response.getData());
                preloadAdditionalCourseInfo();
            } else {
                showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
            }
        });
    }

    /**
     * 预加载教师姓名、上课地点和时间信息，填充到课程对象中。
     * 用于保证表格能显示完整的课程信息。
     */
    private void preloadAdditionalCourseInfo() {
        for (Course course : allCourses) {
            String teacherName = adminCourseService.getTeacherName(course.getTeacher_id());
            course.setTeacherName(teacherName != null ? teacherName : "未知教师");

            String locationInfo = "未安排";
            if (course.getLocation_id() != null) {
                CourseLocation loc = adminCourseService.getLocationById(course.getLocation_id());
                if (loc != null) {
                    locationInfo = loc.getBuilding() + " " + loc.getRoomNumber();
                }
            }
            course.setLocationInfo(locationInfo);

            String scheduleInfo = "未安排";
            if (course.getSchedule_id() != null) {
                CourseSchedule schedule = adminCourseService.getScheduleById(course.getSchedule_id());
                if (schedule != null) {
                    scheduleInfo = formatScheduleTime(schedule);
                }
            }
            course.setScheduleInfo(scheduleInfo);
        }
        allCourseTable.refresh();
    }

    /**
     * 格式化课程时间显示。
     *
     * @param schedule 课程安排
     * @return 格式化的时间字符串
     */
    private String formatScheduleTime(CourseSchedule schedule) {
        return String.format("第%d-%d周 %s 第%d-%d节",
                schedule.getStartWeek(),
                schedule.getEndWeek(),
                convertDayOfWeek(schedule.getDayOfWeek()),
                schedule.getStartPeriod(),
                schedule.getEndPeriod());
    }

    /**
     * 将数字星期转换为中文。
     *
     * @param day 星期数字（1-7）
     * @return 对应的中文星期
     */
    private String convertDayOfWeek(int day) {
        return switch (day) {
            case 1 -> "周一";
            case 2 -> "周二";
            case 3 -> "周三";
            case 4 -> "周四";
            case 5 -> "周五";
            case 6 -> "周六";
            case 7 -> "周日";
            default -> "未知";
        };
    }

    /**
     * 按教学楼搜索教室。
     *
     * @param building 教学楼名称
     */
    private void searchLocationsByBuilding(String building) {
        Response response = adminCourseService.searchLocationsByBuilding(building);
        if (response.isSuccess()) {
            locations.setAll((List<CourseLocation>) response.getData());
        } else {
            showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
        }
    }

    /**
     * 按教室号搜索教室。
     *
     * @param roomNumber 教室号
     */
    private void searchLocationsByRoomNumber(String roomNumber) {
        Response response = adminCourseService.searchLocationsByRoomNumber(roomNumber);
        if (response.isSuccess()) {
            locations.setAll((List<CourseLocation>) response.getData());
        } else {
            showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
        }
    }

    /**
     * 按课程名称搜索课程。
     *
     * @param name 课程名称
     */
    private void searchCoursesByName(String name) {
        Response response = adminCourseService.searchCoursesByName(name);
        if (response.isSuccess()) {
            allCourses.setAll((List<Course>) response.getData());
            preloadAdditionalCourseInfo();
        } else {
            showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
        }
    }

    /**
     * 按课程代码搜索课程。
     *
     * @param code 课程代码
     */
    private void searchCoursesByCode(String code) {
        Response response = adminCourseService.searchCoursesByCode(code);
        if (response.isSuccess()) {
            allCourses.setAll((List<Course>) response.getData());
            preloadAdditionalCourseInfo();
        } else {
            showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
        }
    }

    /**
     * 按教师姓名搜索课程。
     *
     * @param teacher 教师姓名
     */
    private void searchCoursesByTeacher(String teacher) {
        Response response = adminCourseService.searchCoursesByTeacher(teacher);
        if (response.isSuccess()) {
            allCourses.setAll((List<Course>) response.getData());
            preloadAdditionalCourseInfo();
        } else {
            showAlert(Alert.AlertType.ERROR, "错误", response.getMessage());
        }
    }

    /**
     * 编辑指定教室。
     *
     * @param location 教室对象
     */
    private void editLocation(CourseLocation location) {
        Dialog<CourseLocation> dialog = new Dialog<>();
        dialog.setTitle("编辑教室");

        ButtonType saveButtonType = new ButtonType("保存", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField buildingField = new TextField(location.getBuilding());
        TextField roomNumberField = new TextField(location.getRoomNumber());

        grid.add(new Label("教学楼:"), 0, 0);
        grid.add(buildingField, 1, 0);
        grid.add(new Label("教室号:"), 0, 1);
        grid.add(roomNumberField, 1, 1);

        Node saveButton = dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.setDisable(true);

        buildingField.textProperty().addListener((obs, oldVal, newVal) ->
                validateInput(saveButton, buildingField, roomNumberField));
        roomNumberField.textProperty().addListener((obs, oldVal, newVal) ->
                validateInput(saveButton, buildingField, roomNumberField));

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new CourseLocation(location.getId(), buildingField.getText().trim(), roomNumberField.getText().trim());
            }
            return null;
        });

        Optional<CourseLocation> result = dialog.showAndWait();

        result.ifPresent(updated -> {
            Response response = adminCourseService.updateLocation(updated);
            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "成功", "教室更新成功");
                loadAllLocations();
            } else {
                showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
            }
        });
    }

    /**
     * 删除指定教室。
     *
     * @param location 教室对象
     */
    private void deleteLocation(CourseLocation location) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认删除");
        alert.setHeaderText(null);
        alert.setContentText("确定要删除该教室吗？");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Response response = adminCourseService.deleteLocation(location.getId());
            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "成功", "教室删除成功");
                loadAllLocations();
            } else {
                showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
            }
        }
    }

    /**
     * 编辑课程信息。
     *
     * @param course 课程对象
     */
    private void editCourse(Course course) {
        // TODO: 实现课程编辑界面
        showAlert(Alert.AlertType.INFORMATION, "提示", "编辑功能尚未实现");
    }

    /**
     * 删除指定课程。
     *
     * @param courseId 课程 ID
     */
    private void deleteCourse(Integer courseId) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认删除");
        alert.setHeaderText(null);
        alert.setContentText("确定要删除该课程吗？");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            Response response = adminCourseService.deleteCourse(courseId);
            if (response.isSuccess()) {
                showAlert(Alert.AlertType.INFORMATION, "成功", "课程删除成功");
                loadAllCourses();
            } else {
                showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
            }
        }
    }

    /**
     * 执行排课任务，并实时更新日志。
     */
    private void scheduleCourses() {
        setLoading(true, "正在执行排课...");
        new Thread(() -> {
            Response response = adminCourseService.scheduleCourses(schedulingLog::appendText);
            Platform.runLater(() -> {
                setLoading(false, "");
                if (response.isSuccess()) {
                    showAlert(Alert.AlertType.INFORMATION, "成功", "排课完成");
                    loadAllCourses();
                } else {
                    showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
                }
            });
        }).start();
    }

    /**
     * 导出课程数据。
     */
    private void exportCourses() {
        setLoading(true, "正在导出课程...");
        new Thread(() -> {
            Response response = adminCourseService.exportCourses();
            Platform.runLater(() -> {
                setLoading(false, "");
                if (response.isSuccess()) {
                    showAlert(Alert.AlertType.INFORMATION, "成功", "课程导出成功");
                } else {
                    showAlert(Alert.AlertType.ERROR, "失败", response.getMessage());
                }
            });
        }).start();
    }

    /**
     * 设置加载状态。
     *
     * @param loading 是否正在加载
     * @param message 状态消息
     */
    private void setLoading(boolean loading, String message) {
        loadingIndicator.setVisible(loading);
        statusLabel.setText(message);
    }

    /**
     * 显示提示框。
     *
     * @param type    提示框类型
     * @param title   提示框标题
     * @param message 提示内容
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
