package LoginMainScene.Controller;

import LoginMainScene.Scene.LoginScene;
import LoginMainScene.Service.ChangePasswordSceneService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static LoginMainScene.Service.ChangePasswordSceneService.UserChangePasswordService;

/**
 * 修改密码控制器类，用于处理用户在界面上的密码修改操作。
 */
public class ChangePasswordController {

    /** 用户名输入框 */
    @FXML
    private TextField usernameField;

    /** 旧密码输入框 */
    @FXML
    private PasswordField oldPasswordField;

    /** 新密码输入框 */
    @FXML
    private PasswordField newPasswordField;

    /** 提示信息标签 */
    @FXML
    private Label messageLabel;

    /**
     * 点击确认按钮时触发的事件处理方法。
     * <p>
     * 功能：
     * <ul>
     *     <li>验证输入字段是否完整</li>
     *     <li>验证新密码长度是否满足要求</li>
     *     <li>调用 {@link ChangePasswordSceneService#UserChangePasswordService(String, String, String)} 修改密码</li>
     *     <li>根据修改结果更新界面提示信息，并在成功时跳转回登录界面</li>
     * </ul>
     *
     * @param event 事件对象
     * @throws Exception 可能在切换场景或调用服务时抛出异常
     */
    @FXML
    private void onConfirm(ActionEvent event) throws Exception {
        String username = usernameField.getText().trim();
        String oldPwd = oldPasswordField.getText();
        String newPwd = newPasswordField.getText();

        if (username.isEmpty() || oldPwd.isEmpty() || newPwd.isEmpty()) {
            messageLabel.setText("请完整填写所有字段。");
            return;
        }

        if (newPwd.length() < 6) {
            messageLabel.setText("新密码长度至少 6 位。");
            return;
        }

        if (UserChangePasswordService(username, oldPwd, newPwd)) {
            messageLabel.setText("密码修改成功");
            LoginScene loginScene = new LoginScene();
            loginScene.showloginScene();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.close();
        } else {
            messageLabel.setText("密码修改失败");
        }
    }
}
