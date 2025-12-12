package LoginMainScene.Controller;

import LoginMainScene.Scene.LoginScene;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.regex.Pattern;

import static LoginMainScene.Service.RegisterSceneService.*;

/**
 * 注册界面控制器类，用于处理用户注册相关操作。
 * <p>
 * 功能：
 * <ul>
 *     <li>填写用户名、密码、邮箱、手机号、真实姓名、角色、性别及头像</li>
 *     <li>验证输入合法性</li>
 *     <li>上传头像图片</li>
 *     <li>提交注册信息并跳转回登录界面</li>
 * </ul>
 */
public class RegisterSceneController {

    // =======================
    // FXML绑定控件
    // =======================

    /** 用户名输入框 */
    @FXML
    private TextField username;

    /** 密码输入框 */
    @FXML
    private PasswordField password;

    /** 角色输入框（1=老师,2=学生） */
    @FXML
    private TextField role;

    /** 邮箱输入框 */
    @FXML
    private TextField email;

    /** 手机号输入框 */
    @FXML
    private TextField phone;

    /** 真实姓名输入框 */
    @FXML
    private TextField realName;

    /** 男性单选按钮 */
    @FXML
    private RadioButton male;

    /** 女性单选按钮 */
    @FXML
    private RadioButton female;

    /** 头像显示控件 */
    @FXML
    private ImageView avatar;

    /** 性别 ToggleGroup */
    @FXML
    private ToggleGroup genderGroup;

    /** 提交按钮 */
    @FXML
    private Button submit;

    // =======================
    // 初始化
    // =======================

    /**
     * 初始化方法，在界面加载时执行。
     * <p>
     * 功能：
     * <ul>
     *     <li>初始化性别单选组</li>
     *     <li>默认选中男性</li>
     * </ul>
     */
    @FXML
    public void initialize() {
        genderGroup = new ToggleGroup();
        male.setToggleGroup(genderGroup);
        female.setToggleGroup(genderGroup);
        male.setSelected(true);
    }

    // =======================
    // 正则规则
    // =======================

    /** 邮箱格式验证正则 */
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^\\w+@\\w+\\.[a-zA-Z]+$");

    /** 手机号格式验证正则 */
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");

    // =======================
    // FXML方法
    // =======================

    /**
     * 处理头像上传。
     * <p>
     * 功能：
     * <ul>
     *     <li>弹出文件选择对话框选择图片</li>
     *     <li>加载选择的图片到 ImageView</li>
     *     <li>保存图片路径到 ImageView 的 userData 以便后续使用</li>
     * </ul>
     */
    @FXML
    protected void handleAvatarUpload() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("选择头像");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg")
        );

        Stage owner = null;
        if (avatar != null && avatar.getScene() != null) {
            owner = (Stage) avatar.getScene().getWindow();
        }

        File selectedFile = chooser.showOpenDialog(owner);
        if (selectedFile != null) {
            try {
                Image img = new Image(selectedFile.toURI().toString());
                avatar.setImage(img);
                avatar.setUserData(selectedFile.getAbsolutePath());
            } catch (Exception e) {
                showAlert("头像加载失败：" + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    /**
     * 处理注册表单提交。
     * <p>
     * 功能：
     * <ul>
     *     <li>验证各字段合法性（用户名、密码、邮箱、手机号、角色）</li>
     *     <li>调用 {@link #UserRegisterService(String, String, int, String, String, String, boolean, String)} 完成注册</li>
     *     <li>注册成功后跳转到登录界面</li>
     * </ul>
     *
     * @throws IOException 加载登录界面可能抛出异常
     */
    @FXML
    protected void handleSubmit() throws IOException {
        if (isEmpty(username)) {
            showAlert("用户名不能为空", Alert.AlertType.WARNING);
            return;
        }

        if (password == null || password.getText() == null || password.getText().trim().isEmpty()) {
            showAlert("密码不能为空", Alert.AlertType.WARNING);
            return;
        }

        if (password.getText().length() < 6) {
            showAlert("密码长度至少 6 位", Alert.AlertType.WARNING);
            return;
        }

        if (!isValidEmail(email.getText())) {
            showAlert("邮箱格式不正确", Alert.AlertType.WARNING);
            return;
        }

        if (!isValidPhone(phone.getText())) {
            showAlert("手机号格式不正确", Alert.AlertType.WARNING);
            return;
        }

        if (!isValidRole(role.getText())) {
            showAlert("角色需为1(老师)或2(学生)", Alert.AlertType.WARNING);
            return;
        }

        String gender = getSelectedGender();
        String avatarPath = null;
        if (avatar != null && avatar.getUserData() instanceof String) {
            avatarPath = (String) avatar.getUserData();
        }

        boolean sig = UserRegisterService(username.getText(), password.getText(), Integer.parseInt(role.getText()),
                email.getText(), phone.getText(), realName.getText(), male.isSelected(), avatarPath);
        if (sig) {
            showAlert("注册成功！", Alert.AlertType.INFORMATION);
        } else {
            showAlert("注册失败！", Alert.AlertType.ERROR);
            return;
        }

        LoginScene loginScene = new LoginScene();
        loginScene.showloginScene();
        if (submit != null && submit.getScene() != null) {
            Stage stage = (Stage) submit.getScene().getWindow();
            if (stage != null) stage.close();
        }
    }

    // =======================
    // 工具方法
    // =======================

    /**
     * 判断输入框是否为空。
     *
     * @param field 输入框
     * @return true 如果为空
     */
    private boolean isEmpty(TextField field) {
        if (field == null) return true;
        String t = field.getText();
        return t == null || t.trim().isEmpty();
    }

    /**
     * 验证邮箱格式是否合法。
     *
     * @param email 邮箱字符串
     * @return true 合法
     */
    private boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * 验证手机号格式是否合法。
     *
     * @param phone 手机号字符串
     * @return true 合法
     */
    private boolean isValidPhone(String phone) {
        if (phone == null) return false;
        return PHONE_PATTERN.matcher(phone).matches();
    }

    /**
     * 验证角色是否合法。
     *
     * @param role 角色字符串
     * @return true 合法
     */
    private boolean isValidRole(String role) {
        if (role == null) return false;
        try {
            int value = Integer.parseInt(role.trim());
            return value == 1 || value == 2;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 弹出提示框。
     *
     * @param message 提示内容
     * @param type 提示类型
     */
    private void showAlert(String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * 获取选中的性别。
     *
     * @return "男" 或 "女"，未选中返回 null
     */
    public String getSelectedGender() {
        if (genderGroup == null) return null;
        Toggle sel = genderGroup.getSelectedToggle();
        if (sel == null) return null;
        if (sel == male) return "男";
        if (sel == female) return "女";
        return null;
    }
}
