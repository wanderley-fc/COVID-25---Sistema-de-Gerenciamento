package Views;

import Uteis.CPFUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import javafx.scene.layout.VBox;
import javafx.scene.image.Image;

public class DlgBuscarController {
    @FXML private TextField txtCpf;
    @FXML private Button btnBuscar;
    @FXML private Button btnCancelar;
    
    private Stage dialogStage;
    private String cpf;
    private boolean resposta = false;

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }
    
    public String getCpf() {
        return cpf;
    }
    
    public boolean getResposta() {
        return resposta;
    }

    @FXML
    private void initialize() {
        CPFUtils.addMask(txtCpf);
    }

    @FXML
    private void handleBuscar() {
        String cpfDigitado = txtCpf.getText();

        if(cpfDigitado.length() == 11) {
            cpfDigitado = CPFUtils.formatCPF(cpfDigitado);
        }

        if (cpfDigitado == null || cpfDigitado.trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Campo Inválido");
            alert.setHeaderText("Por favor, digite um CPF");
            alert.showAndWait();

        }  
        else if(cpfDigitado.length() > 14) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("CPF inválido");
                alert.setHeaderText("O CPF digitado não é válido.");
                alert.showAndWait();
        }
        
        else if(!CPFUtils.isValidCPF(cpfDigitado)) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("CPF inválido");
                alert.setHeaderText("O CPF \"" + cpfDigitado + "\" não é válido.");
                alert.showAndWait();
        }
        else {
            cpf = cpfDigitado;
            resposta = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancelar() {
            resposta = false;
            dialogStage.close();
        }
    
    public static String showDialog(Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(DlgBuscarController.class.getResource("DlgBuscar.fxml"));
            VBox page = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Buscar Paciente");
            dialogStage.getIcons().add(new Image(DlgBuscarController.class.getResourceAsStream("/images/lupa.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page));
            
            DlgBuscarController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            
            dialogStage.showAndWait();
            
            if (controller.getResposta()) {
                return controller.getCpf();
            } else {
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}