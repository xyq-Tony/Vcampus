package BankScene.Scene;


// import BankScene.Controller.BankLoginController;
import BankScene.Controller.BankMainController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * {@code BankMainScene} 是银行主界面的 JavaFX 应用入口类。
 * <p>
 * 该类继承 {@link javafx.application.Application}，用于启动和展示银行主界面。
 * 主要功能：
 * <ul>
 *     <li>加载并显示 {@code BankMainScene.fxml} 文件定义的界面</li>
 *     <li>初始化 {@link BankScene.Controller.BankMainController} 控制器</li>
 *     <li>提供外部方法 {@link #showBankMainScene()} 以便在程序其他部分直接显示银行主界面</li>
 * </ul>
 */
public class BankMainScene extends Application {
    /**
     * 用于展示银行主界面的 {@link Stage} 对象。
     * <p>
     * 此处直接实例化一个新的舞台对象，可在 {@link #showBankMainScene()} 中调用。
     */
    Stage stage = new Stage();

    /**
     * JavaFX 应用的启动方法。
     * <p>
     * 由 JavaFX 框架调用，用于初始化和显示银行主界面窗口。
     *
     * @param stage JavaFX 框架传入的主舞台对象
     * @throws IOException 如果加载 {@code BankMainScene.fxml} 失败则抛出异常
     */
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader();
        // 加载 Bank 的登录界面 FXML
        fxmlLoader.setLocation(BankMainScene.class.getResource("BankMainScene.fxml"));
        Scene scene = new Scene(fxmlLoader.load());

        // 获取控制器
        BankMainController controller = fxmlLoader.getController();

        // 配置窗口
        stage.setTitle("银行主界面");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    /**
     * Java 程序入口方法。
     * <p>
     * 启动 JavaFX 应用，最终会调用 {@link #start(Stage)}。
     *
     * @param args 启动参数
     */
    public static void main(String[] args) {
        launch();
    }

    /**
     * 提供一个方法供外部调用，直接显示银行主界面。
     * <p>
     * 该方法会调用 {@link #start(Stage)} 方法并传入本类中的 {@link #stage} 对象，
     * 从而实现手动显示主界面。
     *
     * @throws IOException 如果加载界面资源文件失败则抛出异常
     */
    public void showBankMainScene() throws IOException {
        start(stage);
    }
}
