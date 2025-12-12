package StuStatusScene.Scene;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 学籍设置场景类
 * <p>
 * 用于显示设置学生学籍信息的窗口。
 * 继承自 JavaFX 的 Application，可单独启动或从主界面调用。
 */
public class SetStudentStatusScene extends Application {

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
        FXMLLoader fxmlLoader = new FXMLLoader(SetStudentStatusScene.class.getResource("SetStudentStatusScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        stage.setTitle("设置学籍");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * 对外提供方法显示学籍设置窗口
     *
     * @throws IOException 如果加载 FXML 文件失败
     */
    public void showSetStudentStatusScene() throws IOException {
        start(stage);
    }
}
