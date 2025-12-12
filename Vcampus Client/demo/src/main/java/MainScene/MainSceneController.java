package MainScene;

import BankScene.Controller.BankMainController;
import Client.ClientService;
import LoginMainScene.Controller.LoginSceneController;
import LoginMainScene.Scene.LoginScene;
import LoginMainScene.Scene.RegisterScene;
import LoginMainScene.Service.LoginResponseService;
import StuStatusScene.Controller.ShowAllStuStatusController;
import UserScene.UserInfoScene;
import common.Entity.Student;
import common.Entity.User;
import common.network.ClientThread;
import common.network.Response;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import static StuStatusScene.Service.StudentStatusService.*;

/**
 * 主界面控制器类。
 * <p>
 * 管理整个主界面的右侧内容切换、顶部栏登录/登出状态、
 * 用户信息显示、以及各功能页面（学生信息、选课、商店、银行、图书馆）的打开。
 */
@Getter
@Setter
public class MainSceneController {

    private static final Logger logger = LoggerFactory.getLogger(MainSceneController.class);

    /** 内容区域，用于动态加载右侧子界面 */
    @FXML
    private BorderPane contentArea;

    /** 登录按钮 */
    @FXML
    private Button LoginButton;

    /** 注册按钮 */
    @FXML
    private Button RegisterButton;

    /** 顶部栏容器 */
    @FXML
    private HBox topBar;

    /** 登录状态标记 */
    private boolean loginflag = false;

    /** 当前学生信息 */
    private Student currentStudent;

    /** 当前用户信息 */
    private User currentUser;

    /** 登录响应解析服务单例 */
    private static final LoginResponseService loginResponseService = LoginResponseService.getInstance();

    /**
     * 显示用户信息到顶部栏，包括头像、用户名和登出按钮。
     * <p>
     * 根据头像路径判断加载本地图片、绝对路径或默认头像。
     *
     * @param username 用户名
     * @param avatarPath 用户头像路径
     */
    @FXML
    public void showUserInfo(String username, String avatarPath){
        topBar.getChildren().clear();

        logger.info("图像位置{}", avatarPath);

        Image image;

        if (avatarPath == null || avatarPath.trim().isEmpty()) {
            image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
        }
        else if (avatarPath.contains(":") || avatarPath.startsWith("/") || avatarPath.startsWith("\\")) {
            try {
                File file = new File(avatarPath);
                if (file.exists() && file.isFile()) {
                    image = new Image(file.toURI().toString());
                } else {
                    image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
                }
            } catch (Exception e) {
                image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
            }
        } else {
            InputStream stream = getClass().getResourceAsStream(avatarPath);
            if (stream != null) {
                image = new Image(stream);
            } else {
                image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
            }
        }

        ImageView avatar = new ImageView(image);
        avatar.setFitWidth(30);
        avatar.setFitHeight(30);

        Label nameLabel = new Label(username);
        nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #333;");

        avatar.setOnMouseClicked(event -> {
            try {
                openUserInfo();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
        nameLabel.setOnMouseClicked(event -> {
            try {
                openUserInfo();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        Button logoutButton = new Button("登出");
        logoutButton.setStyle("-fx-font-size: 13px; -fx-text-fill: #d9534f;");
        logoutButton.setOnAction(event -> {
            try {
                handleLogout();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.getChildren().addAll(avatar, nameLabel, logoutButton);
        loginflag = false;
    }

    /**
     * 处理用户登出逻辑，清空顶部栏并恢复登录/注册按钮。
     *
     * @throws IOException 异常抛出
     */
    private void handleLogout() throws IOException {
        topBar.getChildren().clear();

        Button registerButton = new Button("注册");
        registerButton.setOnAction(event -> {
            try {
                handleRegister();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        Button loginButton = new Button("登录");
        loginButton.setOnAction(event -> {
            try {
                handleLogin(event);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });

        Separator separator = new Separator();
        separator.setOrientation(Orientation.VERTICAL);

        topBar.setAlignment(Pos.CENTER_RIGHT);
        topBar.getChildren().addAll(registerButton, separator, loginButton);
    }

    /**
     * 打开用户信息界面。
     *
     * @throws IOException 异常抛出
     */
    private void openUserInfo() throws IOException {
        UserInfoScene userInfoScene = new UserInfoScene();
        userInfoScene.showUserInfoScene(currentUser);
    }

    /**
     * 处理注册按钮点击事件，跳转注册界面。
     *
     * @throws IOException 异常抛出
     */
    @FXML
    private void handleRegister() throws IOException {
        RegisterScene registerScene = new RegisterScene();
        registerScene.showRegisterScene();
        Stage stage = (Stage) RegisterButton.getScene().getWindow();
        stage.close();
    }

    /**
     * 处理登录按钮点击事件，跳转登录界面。
     *
     * @param event ActionEvent
     * @throws IOException 异常抛出
     */
    @FXML
    private void handleLogin(ActionEvent event) throws IOException {
        LoginScene loginScene = new LoginScene();
        loginScene.showloginScene();
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }

    /**
     * 打开学生页面，加载学生或管理员学籍信息。
     */
    @FXML
    private void openStudentPage() {
        if (!loginflag) {
            showAlert("提示", "请先登录");
            return;
        }
        ClientThread clientThread = ClientService.getInstance().getClientThread();
        if (clientThread == null || clientThread.getCurrentSession() == null) {
            showAlert("错误", "未建立客户端会话，请重新登录");
            return;
        }
        int role = clientThread.getCurrentSession().getRole();

        if(role == 2) {
            Response<?> response = ShowStudentStatus(currentUser.getId());
            if (response.isSuccess()) {
                try {
                    Response<Student> studentResponse = loginResponseService.parseResponse(response, Student.class);
                    if (studentResponse.isSuccess()) {
                        currentStudent = studentResponse.getData();
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/StuStatusScene/FXML/StudentStatusScene.fxml"));
                    BorderPane studentPane = loader.load();
                    StuStatusScene.Controller.StudentStatusController controller = loader.getController();

                    controller.setAvatar(currentStudent.getAvatar());
                    controller.setRealName(currentStudent.getRealName());
                    controller.setUsername(currentStudent.getUsername());
                    controller.setStuId(currentStudent.getStudent_id());
                    controller.setGender(currentStudent.getGender() ? 1 : 2);
                    controller.setAge(currentStudent.getAge());
                    controller.setSchoolYear(currentStudent.getSchool_year());
                    controller.setSemester(currentStudent.getMysemester());
                    controller.setClassId(currentStudent.getClass_id());
                    controller.setCollege(currentStudent.getCollege());
                    controller.setEmail(currentStudent.getEmail());
                    controller.setPhone(currentStudent.getPhone());
                    controller.setEmergencyNumber(currentStudent.getEmergency_number());
                    controller.setFamilyNumber(currentStudent.getFamily_number());

                    contentArea.setCenter(studentPane);

                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/StuStatusScene/FXML/SetStudentStatusScene.fxml"));
                    Pane registerPane = loader.load();
                    Stage stage = new Stage();
                    stage.setTitle("注册学籍");
                    stage.initModality(Modality.APPLICATION_MODAL);
                    stage.setScene(new Scene(registerPane));
                    stage.showAndWait();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else if (role == 0) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/StuStatusScene/FXML/ShowAllStuStatusScene.fxml"));
                AnchorPane adminPane = loader.load();
                ShowAllStuStatusController controller = loader.getController();
                contentArea.setCenter(adminPane);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 打开选课页面，按用户角色加载不同界面。
     */
    @FXML
    private void openCoursePage() {
        if(!loginflag){
            showAlert("提示", "请先登录");
            return;
        }
        try {
            Integer currentRole = currentUser.getRole();
            logger.info("角色代码{}",currentRole);
            BorderPane courseSystem;
            switch (currentRole){
                case 2:
                    courseSystem = FXMLLoader.load(getClass().getResource("/Course/studentCourse.fxml"));
                    break;
                case 0:
                    courseSystem = FXMLLoader.load(getClass().getResource("/Course/adminCourse.fxml"));
                    break;
                default:
                    courseSystem = FXMLLoader.load(getClass().getResource("/Course/teacherCourse.fxml"));
            }

            contentArea.getChildren().clear();
            contentArea.setCenter(courseSystem);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载选课系统: " + e.getMessage());
        }
    }

    /**
     * 打开校园商店页面。
     */
    @FXML
    private void openShopPage() {
        try {
            BorderPane shopView = FXMLLoader.load(
                    getClass().getResource("/Store/store.fxml")
            );

            contentArea.getChildren().clear();
            contentArea.setCenter(shopView);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载校园商店: " + e.getMessage());
        }
    }

    /**
     * 打开校园银行页面，根据当前登录用户显示信息。
     */
    @FXML
    private void openBankPage() {
        if (!loginflag) {
            showAlert("提示", "请先登录");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Bank/BankMainScene.fxml"));
            BorderPane bankPage = loader.load();

            BankMainController bankController = loader.getController();
            bankController.setUserInfo(currentUser.getId(), currentUser.getUsername());

            contentArea.getChildren().clear();
            contentArea.setCenter(bankPage);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载校园银行界面: " + e.getMessage());
        }
    }

    /**
     * 打开图书馆管理页面，并将当前 MainSceneController 传入 QuerySceneController。
     */
    @FXML
    private void openLibraryPage() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Library/QueryScene.fxml"));
            Node queryPage = loader.load();

            LibraryScene.Controller.QuerySceneController controller = loader.getController();
            controller.setMainController(this);

            setContent(queryPage);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("错误", "无法加载图书管理系统: " + e.getMessage());
        }
    }

    /**
     * 弹出提示信息窗口。
     *
     * @param title 窗口标题
     * @param message 提示内容
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * 设置右侧内容区域显示指定节点。
     *
     * @param node 要显示的节点
     */
    public void setContent(Node node) {
        contentArea.setCenter(node);
    }
}

