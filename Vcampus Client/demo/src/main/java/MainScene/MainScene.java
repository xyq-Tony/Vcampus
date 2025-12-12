package MainScene;

import Client.ClientService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Parent;

/**
 * 主界面应用程序类，继承自 JavaFX {@link Application}。
 * <p>
 * 该类负责启动主界面窗口，并初始化客户端服务线程 {@link ClientService}。
 * 可通过 {@link #showMainScene()} 方法再次显示主界面。
 */
public class MainScene extends Application {

    /** 主舞台 */
    Stage stage = new Stage();

    /**
     * JavaFX 应用程序入口方法，用于启动主界面。
     * <p>
     * 初始化 {@link ClientService}，加载 FXML 并显示主界面。
     *
     * @param stage JavaFX 舞台
     * @throws Exception 如果 FXML 加载或客户端初始化失败
     */
    @Override
    public void start(Stage stage) throws Exception {
        // 启动 clientService 线程
        ClientService clientService = ClientService.getInstance();
        clientService.initialize();

        Parent root = FXMLLoader.load(getClass().getResource("/MainScene/MainScene.fxml"));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * 显示主界面，可用于在程序运行中再次打开主窗口。
     *
     * @throws Exception 如果启动主界面失败
     */
    public void showMainScene() throws Exception {
        start(stage);
    }

    /**
     * 程序入口方法。
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        launch(args);
    }
}
