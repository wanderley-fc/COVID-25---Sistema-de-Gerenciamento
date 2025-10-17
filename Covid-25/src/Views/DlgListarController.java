package Views;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;

public class DlgListarController {

    @FXML private TextArea txtConteudo;
    private Stage dialogStage;

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setConteudo(String conteudo) {
        txtConteudo.setText(conteudo);
    }

    @FXML
    private void handleExportar() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salvar relatório");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Arquivos de Texto", "*.txt")
        );
        fileChooser.setInitialFileName("relatorio_covid25.txt");
        
        File file = fileChooser.showSaveDialog(dialogStage);
        
        if (file != null) {
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(txtConteudo.getText());
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Exportação concluída");
                alert.setHeaderText(null);
                alert.setContentText("Dados exportados com sucesso para:\n" + file.getAbsolutePath());
                alert.showAndWait();
                
            } catch (IOException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Erro na exportação");
                alert.setHeaderText("Não foi possível salvar o arquivo");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }

    public static void showDialog(Stage owner, String conteudo) {
        try {
            FXMLLoader loader = new FXMLLoader(DlgListarController.class.getResource("DlgListar.fxml"));
            BorderPane page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Listagem de Registros");
            dialogStage.getIcons().add(new Image(DlgListarController.class.getResourceAsStream("/images/list.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(owner);
            dialogStage.setScene(new Scene(page, 600, 600));

            DlgListarController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setConteudo(conteudo);

            dialogStage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}