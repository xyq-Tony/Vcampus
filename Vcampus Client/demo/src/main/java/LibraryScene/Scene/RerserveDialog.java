package LibraryScene.Scene;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;

import java.io.IOException;

/**
 * 图书预约界面
 */
public class RerserveDialog extends Dialog<Void> {
    public RerserveDialog() {
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("RerserveDialog.fxml"));
            DialogPane dialogPane=loader.load();
            this.setDialogPane(dialogPane);
            this.setTitle("预约确认");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
