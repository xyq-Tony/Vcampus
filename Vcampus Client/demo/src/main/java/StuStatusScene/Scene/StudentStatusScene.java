package StuStatusScene.Scene;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 学生学籍信息显示场景类
 * <p>
 * 用于展示单个学生的学籍信息。
 * 继承自 JavaFX 的 Application，可单独启动或从主界面调用。
 */
public class StudentStatusScene extends Application {

    /** 窗口 Stage 对象 */
    Stage stage = new Stage();

    /**
     * JavaFX 启动入口方法
     *
     * @param stage 主窗口 Stage
     * @throws IOException 如果加载 FXML 文件失败
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(StudentStatusScene.class.getResource("StudentStatusScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("学籍查询");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * 对外提供方法显示学生学籍信息窗口
     *
     * @throws IOException 如果加载 FXML 文件失败
     */
    public void showStudentStatusScene() throws IOException {
        start(stage);
    }
}
