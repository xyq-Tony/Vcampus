package LibraryScene.Scene;

import LibraryScene.Controller.AddNewBookDialogController;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

import java.io.IOException;

/**
 * 添加新书的界面
 */
public class AddNewBookDialog extends Dialog<Void> {
    public AddNewBookDialog(){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddNewBookDialog.fxml"));
            DialogPane dialogPane = loader.load();
            AddNewBookDialogController controller = loader.getController();

            this.setTitle("添加新书");
            this.setDialogPane(dialogPane);
        }catch(IOException e){
            e.printStackTrace();
        }
    }
}
