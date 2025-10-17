package Views;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.layout.VBox;

public class DlgSobreController {
    @FXML private ImageView imgLogo;
    
    private Stage dialogStage;
    private boolean okClicked = false;

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }
    
    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        okClicked = true;
        dialogStage.close();
    }
    
    public static void showDialog(Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(DlgSobreController.class.getResource("DlgSobre.fxml"));
            VBox page = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Sobre");
            dialogStage.getIcons().add(new Image(DlgSobreController.class.getResourceAsStream("/images/main.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page));
            
            DlgSobreController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}