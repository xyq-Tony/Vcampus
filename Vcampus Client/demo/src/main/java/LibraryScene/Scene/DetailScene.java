package LibraryScene.Scene;

import LibraryScene.Controller.DetailSceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 图书详情的界面
 */
public class DetailScene extends Application {
    Stage stage = new Stage();
    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("DetailScene.fxml"));
        Scene scene = new Scene(loader.load());
        DetailSceneController controller = loader.getController();
        stage.setScene(scene);
        stage.setTitle("详情页面");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public void showDetailScene() throws IOException{
        start(stage);
    }
}
