package LibraryScene.Scene;

import LibraryScene.Controller.QuerySceneController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javax.naming.spi.StateFactory;
import java.io.IOException;

/**
 * 图书查询界面
 */
public class QueryScene extends Application {

    Stage stage=new Stage();

    @Override
    public void start(Stage primaryStage) throws IOException{
        FXMLLoader loader = new FXMLLoader();
        loader.setLocation(getClass().getResource("QueryScene.fxml"));
        Scene scene = new Scene(loader.load());
        QuerySceneController controller = loader.getController();
        stage.setTitle("查询图书");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {launch();}
    public void showQueryScene() throws IOException {
        start(stage);
    }
}
