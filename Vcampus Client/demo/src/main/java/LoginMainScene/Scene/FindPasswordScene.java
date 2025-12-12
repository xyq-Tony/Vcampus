package LoginMainScene.Scene;

import LoginMainScene.Controller.FindPasswordController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 找回密码界面类，用于显示找回密码的 JavaFX 界面。
 * <p>
 * 继承自 {@link Application}，提供方法显示找回密码窗口。
 */
public class FindPasswordScene extends Application {

    /** 当前舞台 */
    Stage stage = new Stage();

    /**
     * JavaFX 应用程序入口，显示找回密码界面。
     *
     * @param stage 主舞台
     * @throws IOException 加载 FXML 文件可能抛出异常
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(FindPasswordScene.class.getResource("/LoginMainScene/FXML/FindPasswordScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        FindPasswordController controller = fxmlLoader.getController();
        stage.setTitle("找回密码");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * 程序主入口，用于单独启动找回密码界面。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * 显示找回密码界面。
     *
     * @throws IOException 加载 FXML 文件可能抛出异常
     */
    public void showFindPasswordScene() throws IOException {
        start(stage);
    }
}
