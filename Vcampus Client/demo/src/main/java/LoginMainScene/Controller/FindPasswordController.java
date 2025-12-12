package LoginMainScene.Controller;

import LoginMainScene.Scene.LoginScene;
import LoginMainScene.Service.FindPasswordSceneService;
import common.util.JavaMailUtil;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Random;
import java.util.regex.Pattern;

import static LoginMainScene.Service.FindPasswordSceneService.*;

/**
 * 找回密码控制器类，用于用户通过邮箱找回密码的界面逻辑。
 * <p>
 * 提供功能：
 * <ul>
 *     <li>输入邮箱地址并发送验证码</li>
 *     <li>验证验证码</li>
 *     <li>修改密码并跳转回登录界面</li>
 * </ul>
 */
public class FindPasswordController {

    /** 邮箱输入框 */
    @FXML
    private TextField emailField;

    /** 发送验证码按钮 */
    @FXML
    private Button sendCodeButton;

    /** 验证码输入框 */
    @FXML
    private TextField codeField;

    /** 新密码输入框 */
    @FXML
    private PasswordField newPasswordField;

    /** 确认新密码输入框 */
    @FXML
    private PasswordField confirmPasswordField;

    /** 消息提示标签 */
    @FXML
    private Label messageLabel;

    /** 确认修改密码按钮 */
    @FXML
    private Button confirmButton;

    /** 当前验证码 */
    private String currentCode = null;

    /** 简单邮箱正则（用于基本校验） */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
    );

    /** 发送验证码按钮的倒计时（秒） */
    private static final int SEND_COOLDOWN_SECONDS = 60;

    /**
     * 初始化方法，在界面加载时执行。
     */
    @FXML
    private void initialize() {
        messageLabel.setText("");
    }

    /**
     * 点击“发送验证码”按钮时触发。
     * <p>
     * 功能：
     * <ul>
     *     <li>验证邮箱格式</li>
     *     <li>检查邮箱是否注册</li>
     *     <li>生成六位验证码并发送到邮箱</li>
     *     <li>按钮倒计时，防止频繁发送</li>
     * </ul>
     *
     * @param event 点击事件
     * @throws MessagingException 邮件发送异常
     */
    @FXML
    private void onSendCode(ActionEvent event) throws MessagingException {
        String email = emailField.getText() == null ? "" : emailField.getText().trim();
        if (email.isEmpty()) {
            messageLabel.setText("请输入邮箱地址。");
            return;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            messageLabel.setText("请输入有效的邮箱地址。");
            return;
        }
        try {
            boolean emailExists = CheckEmailService(email);
            if (!emailExists) {
                messageLabel.setText("该邮箱不存在或未注册。");
                return; // 提前终止流程
            }
        } catch (InterruptedException e) {
            messageLabel.setText("请求超时，请重试。");
            return;
        }
        // 生成 6 位验证码
        currentCode = generateSixDigitCode();
        Session session = JavaMailUtil.createSession();

        // 创建邮件对象
        MimeMessage message = new MimeMessage(session);
        message.setSubject("验证码");
        message.setText("您的验证码为：" + currentCode);
        message.setFrom(new InternetAddress("2056637716@qq.com")); // 发送方
        message.setRecipient(Message.RecipientType.TO, new InternetAddress(email));

        // 发送
        Transport.send(message);
        disableSendButtonWithCountdown(SEND_COOLDOWN_SECONDS);
    }

    /**
     * 点击“确认”按钮时触发。
     * <p>
     * 功能：
     * <ul>
     *     <li>校验输入邮箱、验证码、新密码及确认密码</li>
     *     <li>调用 {@link FindPasswordSceneService#UserChangePwByEmail(String, String)} 修改密码</li>
     *     <li>修改成功后跳转回登录界面</li>
     * </ul>
     *
     * @param event 点击事件
     * @throws Exception 修改密码或场景切换可能抛出异常
     */
    @FXML
    private void onConfirm(ActionEvent event) throws Exception {
        String inputCode = codeField.getText() == null ? "" : codeField.getText().trim();
        String newPwd = newPasswordField.getText() == null ? "" : newPasswordField.getText();
        String confirmPwd = confirmPasswordField.getText() == null ? "" : confirmPasswordField.getText();

        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            messageLabel.setText("请先输入邮箱并发送验证码。");
            return;
        }

        if (inputCode.isEmpty()) {
            messageLabel.setText("请输入验证码。");
            return;
        }

        if (currentCode == null) {
            messageLabel.setText("请先发送验证码。");
            return;
        }

        if (!inputCode.equals(currentCode)) {
            messageLabel.setText("验证码错误或已过期，请重新获取。");
            return;
        }

        if (newPwd.isEmpty() || confirmPwd.isEmpty()) {
            messageLabel.setText("请填写新密码并确认。");
            return;
        }

        if (newPwd.length() < 6) {
            messageLabel.setText("新密码长度至少为 6 位。");
            return;
        }

        if (!newPwd.equals(confirmPwd)) {
            messageLabel.setText("两次输入的密码不一致。");
            return;
        }
        UserChangePwByEmail(emailField.getText().trim(), newPwd);
        currentCode = null;
        LoginScene loginScene = new LoginScene();
        loginScene.showloginScene();
        Stage stage = (Stage) sendCodeButton.getScene().getWindow();
        stage.close();
    }

    /**
     * 生成 6 位随机验证码。
     *
     * @return 6 位数字验证码字符串
     */
    private String generateSixDigitCode() {
        Random rnd = new Random();
        int num = rnd.nextInt(900000) + 100000; // 100000 - 999999
        return String.valueOf(num);
    }

    /**
     * 禁用发送按钮并开始倒计时。
     *
     * @param seconds 倒计时秒数
     */
    private void disableSendButtonWithCountdown(int seconds) {
        sendCodeButton.setDisable(true);
        final int[] remaining = {seconds};
        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remaining[0]--;
            if (remaining[0] <= 0) {
                sendCodeButton.setText("发送验证码");
                sendCodeButton.setDisable(false);
            } else {
                sendCodeButton.setText("重新发送(" + remaining[0] + "s)");
            }
        }));
        timeline.setCycleCount(seconds);
        sendCodeButton.setText("重新发送(" + remaining[0] + "s)");
        timeline.play();
    }
}
