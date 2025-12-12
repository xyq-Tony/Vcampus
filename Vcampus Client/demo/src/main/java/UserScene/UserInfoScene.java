package UserScene;

import common.Entity.User;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 用户信息场景类
 * <p>
 * 用于显示用户详细信息的独立窗口。可以通过 {@link #showUserInfoScene(User)} 方法
 * 将用户对象传入并展示用户信息。
 */
public class UserInfoScene extends Application {

    /** 场景窗口 */
    Stage stage = new Stage();

    /**
     * JavaFX 应用入口方法，用于启动用户信息界面。
     *
     * @param stage 主舞台
     * @throws IOException 加载 FXML 文件失败时抛出
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader();
        fxmlLoader.setLocation(UserInfoScene.class.getResource("/UserScene/UserInfoScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("用户信息");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * Java 应用入口方法
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * 显示用户信息窗口，并将指定用户对象的数据填充到界面。
     * <p>
     * 该窗口为模态窗口，会阻塞调用它的父窗口。
     *
     * @param user {@link User} 用户对象
     * @throws IOException 加载 FXML 文件失败时抛出
     */
    public void showUserInfoScene(User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/UserScene/UserInfoScene.fxml"));
        AnchorPane root = loader.load();

        // 获取控制器并设置用户信息
        UserInfoController controller = loader.getController();
        controller.setUser(user);

        stage.setTitle("用户信息");
        stage.setScene(new Scene(root));
        stage.initModality(javafx.stage.Modality.APPLICATION_MODAL); // 阻塞主窗口
        stage.showAndWait();
    }
}
