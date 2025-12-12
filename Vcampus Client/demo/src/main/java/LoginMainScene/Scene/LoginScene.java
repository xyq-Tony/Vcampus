package LoginMainScene.Scene;

import LoginMainScene.Controller.LoginSceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 登录界面类，用于显示登录的 JavaFX 界面。
 * <p>
 * 继承自 {@link Application}，提供方法显示登录窗口。
 */
public class LoginScene extends Application {

    /** 当前舞台 */
    Stage stage = new Stage();

    /**
     * JavaFX 应用程序入口，显示登录界面。
     *
     * @param stage 主舞台
     * @throws IOException 加载 FXML 文件可能抛出异常
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(LoginScene.class.getResource("/LoginMainScene/FXML/LoginScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        LoginSceneController controller = fxmlLoader.getController();
        stage.setTitle("登录");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * 程序主入口，用于单独启动登录界面。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * 显示登录界面。
     *
     * @throws IOException 加载 FXML 文件可能抛出异常
     */
    public void showloginScene() throws IOException {
        start(stage);
    }
}
