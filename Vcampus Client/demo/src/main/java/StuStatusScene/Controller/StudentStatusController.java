package StuStatusScene.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.File;

/**
 * 控制器类，用于显示单个学生的学籍信息。
 * 提供设置头像、姓名、学号、性别、年龄、学年、学期、班级、学院、邮箱、电话及家庭信息的方法。
 */
public class StudentStatusController {

    /** 学生头像显示控件 */
    @FXML private ImageView avatarImageView;

    /** 学生真实姓名标签 */
    @FXML private Label realNameLabel;

    /** 学生用户名标签 */
    @FXML private Label usernameLabel;

    /** 学号标签 */
    @FXML private Label stuIdLabel;

    /** 性别标签 */
    @FXML private Label genderLabel;

    /** 年龄标签 */
    @FXML private Label ageLabel;

    /** 学年标签 */
    @FXML private Label schoolYearLabel;

    /** 学期标签 */
    @FXML private Label semesterLabel;

    /** 班级标签 */
    @FXML private Label classIdLabel;

    /** 学院标签 */
    @FXML private Label collegeLabel;

    /** 邮箱标签 */
    @FXML private Label emailLabel;

    /** 电话标签 */
    @FXML private Label phoneLabel;

    /** 紧急联系人电话标签 */
    @FXML private Label emergencyNumberLabel;

    /** 家庭人数标签 */
    @FXML private Label familyNumberLabel;


    // ====== 设置方法，供外部调用填充数据 ======

    /**
     * 设置学生头像
     * @param imageUrl 本地文件路径或网络地址
     */
    public void setAvatar(String imageUrl) {
        if (imageUrl != null && !imageUrl.isEmpty()) {
            try {
                Image image;
                if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://") || imageUrl.startsWith("file:/")) {
                    // 网络地址 或 已经是 file:/ URL
                    image = new Image(imageUrl, true);
                } else {
                    // 本地文件路径
                    File file = new File(imageUrl);
                    image = new Image(file.toURI().toString(), true);
                }
                avatarImageView.setImage(image);
            } catch (Exception e) {
                e.printStackTrace();
                // 设置默认头像，避免空白
                avatarImageView.setImage(new Image(getClass().getResource("/images/default-avatar.png").toString()));
            }
        }
    }

    /**
     * 设置真实姓名
     * @param name 学生真实姓名
     */
    public void setRealName(String name) { realNameLabel.setText(name); }

    /**
     * 设置用户名
     * @param username 用户名
     */
    public void setUsername(String username) { usernameLabel.setText(username); }

    /**
     * 设置学号
     * @param stuId 学生学号
     */
    public void setStuId(String stuId) { stuIdLabel.setText(stuId); }

    /**
     * 设置性别
     * @param gender 1=男, 2=女, 其他=未知
     */
    public void setGender(int gender) {
        switch (gender) {
            case 1 -> genderLabel.setText("男");
            case 2 -> genderLabel.setText("女");
            default -> genderLabel.setText("未知");
        }
    }

    /**
     * 设置年龄
     * @param age 学生年龄
     */
    public void setAge(int age) { ageLabel.setText(String.valueOf(age)); }

    /**
     * 设置学年
     * @param year 学年
     */
    public void setSchoolYear(String year) { schoolYearLabel.setText(year); }

    /**
     * 设置学期
     * @param semester 学期
     */
    public void setSemester(String semester) { semesterLabel.setText(semester); }

    /**
     * 设置班级
     * @param classId 班级ID
     */
    public void setClassId(String classId) { classIdLabel.setText(classId); }

    /**
     * 设置学院
     * @param college 学院名称
     */
    public void setCollege(String college) { collegeLabel.setText(college); }

    /**
     * 设置邮箱
     * @param email 学生邮箱
     */
    public void setEmail(String email) { emailLabel.setText(email); }

    /**
     * 设置电话
     * @param phone 学生电话
     */
    public void setPhone(String phone) { phoneLabel.setText(phone); }

    /**
     * 设置紧急联系人电话
     * @param number 紧急联系人电话
     */
    public void setEmergencyNumber(String number) { emergencyNumberLabel.setText(number); }

    /**
     * 设置家庭人数
     * @param familyNumber 家庭人数
     */
    public void setFamilyNumber(int familyNumber) { familyNumberLabel.setText(String.valueOf(familyNumber)); }
}
