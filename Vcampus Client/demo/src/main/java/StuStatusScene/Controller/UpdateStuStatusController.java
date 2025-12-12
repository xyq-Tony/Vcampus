package StuStatusScene.Controller;

import Client.ClientService;
import common.network.ClientThread;
import common.network.Response;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import common.Entity.Student;  // 按照你的实际包路径修改
import static StuStatusScene.Service.UpdateStuStatusService.*;

/**
 * 控制器类，用于更新学生的学籍信息。
 * 提供初始化学生信息、编辑可修改字段并提交更新的方法。
 */
public class UpdateStuStatusController {

    /** 当前正在修改的学生对象 */
    private Student student;

    // ====== 不可编辑字段 ======
    /** 学生真实姓名标签 */
    @FXML private Label realNameLabel;

    /** 学生性别标签 */
    @FXML private Label genderLabel;

    // ====== 可编辑字段 ======
    @FXML private TextField stuIdField;
    @FXML private TextField ageField;
    @FXML private TextField schoolYearField;
    @FXML private TextField semesterField;
    @FXML private TextField classIdField;
    @FXML private TextField collegeField;
    @FXML private TextField emergencyNumberField;
    @FXML private TextField familyNumberField;

    /** 更新按钮 */
    @FXML private Button updateButton;

    /** 单例 ClientService */
    private static final ClientService clientService = ClientService.getInstance();

    /**
     * 外部调用，在打开窗口时传入学生对象并初始化数据到控件
     * @param student 学生对象
     */
    public void initializeData(Student student) {
        this.student = student;

        // 不可修改字段
        realNameLabel.setText(student.getRealName());
        genderLabel.setText(student.getGender() ? "男" : "女");

        // 可修改字段
        stuIdField.setText(student.getStudent_id());
        ageField.setText(String.valueOf(student.getAge()));
        schoolYearField.setText(student.getSchool_year());
        semesterField.setText(student.getMysemester());
        classIdField.setText(student.getClass_id());
        collegeField.setText(student.getCollege());
        emergencyNumberField.setText(student.getEmergency_number());
        familyNumberField.setText(String.valueOf(student.getFamily_number()));
    }

    /**
     * 初始化方法，绑定更新按钮点击事件
     */
    @FXML
    private void initialize() {
        updateButton.setOnAction(e -> handleUpdate());
    }

    /**
     * 处理更新按钮点击事件
     * 更新学生信息到后端服务并关闭窗口
     */
    private void handleUpdate() {
        if (student == null) {
            showAlert("错误", "没有学生数据。");
            return;
        }

        try {
            // 更新 student 对象
            student.setStudent_id(stuIdField.getText());
            student.setAge(Integer.parseInt(ageField.getText()));
            student.setSchool_year(schoolYearField.getText());
            student.setMysemester(semesterField.getText());
            student.setClass_id(classIdField.getText());
            student.setCollege(collegeField.getText());
            student.setEmergency_number(emergencyNumberField.getText());
            student.setFamily_number(Integer.parseInt(familyNumberField.getText()));

            // 调用后端更新服务
            Response<?> response = UpdateStuStatus(
                    student.getStudent_id(),
                    student.getAge(),
                    student.getSchool_year(),
                    student.getMysemester(),
                    student.getClass_id(),
                    student.getCollege(),
                    student.getEmergency_number(),
                    student.getFamily_number()
            );

            if (response != null && response.isSuccess()) {
                showAlert("成功", "学生信息已更新！");
            } else {
                showAlert("错误", "更新失败：" + (response != null ? response.getMsg() : "未知错误"));
            }

            // 关闭窗口
            Stage stage = (Stage) updateButton.getScene().getWindow();
            stage.close();

        } catch (NumberFormatException ex) {
            showAlert("输入错误", "请检查数字类型字段（年龄/家庭人数）。");
        }
    }

    /**
     * 显示信息提示框
     * @param title 标题
     * @param msg 内容
     */
    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
