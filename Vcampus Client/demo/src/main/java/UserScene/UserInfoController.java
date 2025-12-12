package UserScene;

import common.Entity.User;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;
import java.io.InputStream;

/**
 * 用户信息控制器类
 * <p>
 * 用于在用户信息界面显示用户的详细信息，包括头像、用户名、密码、角色、状态、邮箱、电话、真实姓名和性别。
 */
public class UserInfoController {

    /** 用户头像控件 */
    @FXML private ImageView avatarImageView;

    /** 用户名控件 */
    @FXML private Label usernameLabel;

    /** 密码控件 */
    @FXML private Label passwordLabel;

    /** 角色控件 */
    @FXML private Label roleLabel;

    /** 状态控件 */
    @FXML private Label statusLabel;

    /** 邮箱控件 */
    @FXML private Label emailLabel;

    /** 电话控件 */
    @FXML private Label phoneLabel;

    /** 真实姓名控件 */
    @FXML private Label realNameLabel;

    /** 性别控件 */
    @FXML private Label genderLabel;

    /**
     * 根据传入的用户对象填充界面显示信息
     *
     * @param user {@link User} 用户对象
     */
    public void setUser(User user) {
        usernameLabel.setText(user.getUsername());
        passwordLabel.setText(user.getPassword());
        roleLabel.setText(user.getRole() != null ? user.getRole().toString() : "");
        statusLabel.setText(user.getStatus() != null ? user.getStatus().toString() : "");
        emailLabel.setText(user.getEmail());
        phoneLabel.setText(user.getPhone());
        realNameLabel.setText(user.getRealName());
        genderLabel.setText(user.getGender() != null ? (user.getGender() ? "男" : "女") : "");

        // 加载头像
        String avatarPath = user.getAvatar();
        Image image;
        if (avatarPath == null || avatarPath.trim().isEmpty()) {
            image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
        } else if (avatarPath.contains(":") || avatarPath.startsWith("/") || avatarPath.startsWith("\\")) {
            File file = new File(avatarPath);
            if (file.exists() && file.isFile()) {
                image = new Image(file.toURI().toString());
            } else {
                image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
            }
        } else {
            InputStream stream = getClass().getResourceAsStream(avatarPath.startsWith("/") ? avatarPath : "/" + avatarPath);
            if (stream != null) {
                image = new Image(stream);
            } else {
                image = new Image(getClass().getResourceAsStream("/icons/default_avatar.png"));
            }
        }
        avatarImageView.setImage(image);
    }
}
