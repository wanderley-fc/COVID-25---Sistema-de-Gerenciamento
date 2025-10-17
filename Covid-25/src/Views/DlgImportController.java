package Views;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import java.io.File;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;

public class DlgImportController {
    @FXML private TextField txtCaminhoArquivo;
    @FXML private Button btnImportar;

    private File arquivoSelecionado;
    private boolean okClicado = false;

    @FXML
    private void initialize() {
        btnImportar.setDisable(true);
    }

    @FXML
    private void onBuscarArquivo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar arquivo de texto");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Arquivos de Texto", "*.txt"),
            new FileChooser.ExtensionFilter("Todos os Arquivos", "*.*")
        );
        
        Window stage = txtCaminhoArquivo.getScene().getWindow();
        arquivoSelecionado = fileChooser.showOpenDialog(stage);
        
        if (arquivoSelecionado != null) {
            txtCaminhoArquivo.setText(arquivoSelecionado.getAbsolutePath());
            btnImportar.setDisable(false);
        }
    }

    @FXML
    private void onImportar() {
        if (arquivoSelecionado != null && arquivoSelecionado.exists()) {
            okClicado = true;
            fecharDialogo();
        }
    }

    @FXML
    private void onCancelar() {
        okClicado = false;
        fecharDialogo();
    }

    private void fecharDialogo() {
        Stage stage = (Stage) txtCaminhoArquivo.getScene().getWindow();
        stage.close();
    }

    public File getArquivoSelecionado() {
        return arquivoSelecionado;
    }

    public boolean isOkClicado() {
        return okClicado;
    }

    public static File showDialog(Stage parentStage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                DlgImportController.class.getResource("DlgImport.fxml"));

            Parent root = loader.load();
            
            Stage dialog = new Stage();
            dialog.setTitle("Importar Dados");
            dialog.getIcons().add(new Image(DlgImportController.class.getResourceAsStream("/images/import.png")));
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(parentStage);
            dialog.setScene(new Scene(root));
            dialog.setResizable(false);
            
            DlgImportController controller = loader.getController();
            dialog.showAndWait();
            
            if (controller.isOkClicado()) {
                return controller.getArquivoSelecionado();
            }
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}