package LibraryScene.Scene;

import LibraryScene.Controller.ManagementController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 图书馆管理的界面
 */
public class ManagementScene extends Application {
    Stage stage=new Stage();

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("ManagementScene.fxml"));
        Scene scene = new Scene(loader.load());
        ManagementController controller=loader.getController();
        stage.setScene(scene);
        stage.setTitle("书库管理");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public void showManagementScene() throws IOException {
        start(stage);
    }
}
