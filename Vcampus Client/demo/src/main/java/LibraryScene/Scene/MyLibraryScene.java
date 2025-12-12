package LibraryScene.Scene;

import LibraryScene.Controller.MyLibrarySceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * 我的图书馆页面
 */
public class MyLibraryScene extends Application {

    Stage stage=new Stage();

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("MyLibraryScene.fxml"));
        Scene scene = new Scene(loader.load());
        MyLibrarySceneController controller = loader.getController();
        stage.setScene(scene);
        stage.setTitle("我的图书馆");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
    public void showMyLibrarySceneController() throws IOException {
        start(stage);
    }
}
