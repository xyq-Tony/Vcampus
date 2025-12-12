package StuStatusScene.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import static StuStatusScene.Service.SetStudentStatusService.*;

/**
 * 学生状态设置控制器类，用于处理学生信息的提交与重置操作。
 */
public class SetStudentStatusController {

    /** 学生学号输入框 */
    @FXML private TextField stuIdField;

    /** 学生年龄输入框 */
    @FXML private TextField ageField;

    /** 学生入学年份输入框 */
    @FXML private TextField schoolYearField;

    /** 学期输入框 */
    @FXML private TextField semesterField;

    /** 班级编号输入框 */
    @FXML private TextField classIdField;

    /** 学院输入框 */
    @FXML private TextField collegeField;

    /** 紧急联系人电话输入框 */
    @FXML private TextField emergencyNumberField;

    /** 家庭联系人电话输入框 */
    @FXML private TextField familyNumberField;

    /** 提交按钮 */
    @FXML private Button submitBtn;

    /** 重置按钮 */
    @FXML private Button resetBtn;

    /**
     * 处理提交按钮点击事件，将学生信息提交到后端服务。
     * 如果提交成功，弹出提示并关闭窗口；失败则显示错误提示。
     */
    @FXML
    private void handleSubmit() {
        String stuId = stuIdField.getText();
        Integer age = Integer.parseInt(ageField.getText());
        String schoolYear = schoolYearField.getText();
        String semester = semesterField.getText();
        String classId = classIdField.getText();
        String college = collegeField.getText();
        String emergencyNumber = emergencyNumberField.getText();
        Integer familyNumber = Integer.parseInt(familyNumberField.getText());

        boolean success = SetStudentStatusService(stuId, age, schoolYear, semester, classId, college, emergencyNumber, familyNumber);
        if (success) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("提交成功");
            alert.setHeaderText(null);
            alert.setContentText("学生状态设置成功");
            alert.showAndWait();
            ((Stage) submitBtn.getScene().getWindow()).close();
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("提交失败");
            alert.setHeaderText(null);
            alert.setContentText("学生状态设置失败");
            alert.showAndWait();
        }
    }

    /**
     * 处理重置按钮点击事件，清空所有输入框内容。
     */
    @FXML
    private void handleReset() {
        stuIdField.clear();
        ageField.clear();
        schoolYearField.clear();
        semesterField.clear();
        classIdField.clear();
        collegeField.clear();
        emergencyNumberField.clear();
        familyNumberField.clear();
    }
}
