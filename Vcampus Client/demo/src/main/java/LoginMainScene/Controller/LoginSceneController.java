package LoginMainScene.Controller;

import LoginMainScene.Scene.ChangePasswordScene;
import LoginMainScene.Scene.FindPasswordScene;
import LoginMainScene.Scene.RegisterScene;
import MainScene.*;
import common.Entity.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static LoginMainScene.Service.LoginSceneService.*;

/**
 * 登录界面控制器类，用于处理登录、注册、修改密码和找回密码操作。
 * <p>
 * 功能：
 * <ul>
 *     <li>用户登录并跳转到主界面</li>
 *     <li>跳转到注册界面</li>
 *     <li>跳转到修改密码界面</li>
 *     <li>跳转到找回密码界面</li>
 * </ul>
 */
public class LoginSceneController {

    /** 日志记录器 */
    private static final Logger logger = LoggerFactory.getLogger(LoginSceneController.class);

    /** 用户名输入框 */
    @FXML
    private TextField username;

    /** 密码输入框 */
    @FXML
    private PasswordField password;

    /** 登录按钮 */
    @FXML
    private Button login;

    /** 注册按钮 */
    @FXML
    private Button register;

    /** 修改密码按钮 */
    @FXML
    private Button ChangePassword;

    /** 找回密码按钮 */
    @FXML
    private Button FindPassword;

    /**
     * 点击登录按钮时触发。
     * <p>
     * 功能：
     * <ul>
     *     <li>验证用户名和密码是否为空</li>
     *     <li>调用 {@link #UserLoginService(String, String)} 进行登录验证</li>
     *     <li>登录成功后加载主界面并传递用户信息</li>
     *     <li>关闭登录窗口</li>
     * </ul>
     *
     * @throws Exception 登录或加载界面时可能抛出的异常
     */
    @FXML
    private void onLoginButtonClick() throws Exception {
        String usernameText = username.getText();
        String passwordText = password.getText();

        // 基础校验
        if (usernameText.isEmpty()) {
            showError("请输入用户名");
            return;
        }
        if (passwordText.isEmpty()) {
            showError("请输入密码");
            return;
        }

        User us = UserLoginService(usernameText, passwordText);
        System.out.println(us);
        if (us.getUsername() == null) {
            showError("登录失败");
            return;
        }

        // 加载主界面
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/MainScene/MainScene.fxml"));
        Parent root = loader.load();

        // 传递用户信息
        MainSceneController controller = loader.getController();
        controller.setCurrentUser(us);
        controller.showUserInfo(usernameText, us.getAvatar());
        controller.setLoginflag(true);

        // 显示主界面
        Stage stage = new Stage();
        stage.setScene(new Scene(root));
        stage.setTitle("主界面");
        stage.show();

        // 关闭登录窗口
        ((Stage) login.getScene().getWindow()).close();
    }

    /**
     * 显示错误提示信息。
     *
     * @param msg 错误消息
     */
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("错误");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    /**
     * 点击注册按钮时触发。
     * <p>
     * 跳转到注册界面并关闭当前登录窗口。
     *
     * @throws Exception 加载注册界面可能抛出异常
     */
    @FXML
    private void onRegisterButtonClick() throws Exception {
        RegisterScene registerScene = new RegisterScene();
        registerScene.showRegisterScene();
        Stage stage = (Stage) register.getScene().getWindow();
        stage.close();
    }

    /**
     * 点击修改密码按钮时触发。
     * <p>
     * 跳转到修改密码界面并关闭当前登录窗口。
     *
     * @throws Exception 加载修改密码界面可能抛出异常
     */
    @FXML
    private void onChangePasswordButtonClick() throws Exception {
        ChangePasswordScene changePasswordScene = new ChangePasswordScene();
        changePasswordScene.showChangePasswordScene();
        Stage stage = (Stage) ChangePassword.getScene().getWindow();
        stage.close();
    }

    /**
     * 点击找回密码按钮时触发。
     * <p>
     * 跳转到找回密码界面并关闭当前登录窗口。
     *
     * @throws Exception 加载找回密码界面可能抛出异常
     */
    @FXML
    private void onFindPasswordButtonClick() throws Exception {
        FindPasswordScene findPasswordScene = new FindPasswordScene();
        findPasswordScene.showFindPasswordScene();
        Stage stage = (Stage) FindPassword.getScene().getWindow();
        stage.close();
    }
}
