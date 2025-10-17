package Views;

import Entities.ObitoEntity;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.time.LocalDate;
import Uteis.CPFUtils;
import Uteis.DateUtils;
import javafx.scene.image.Image;

public class DlgObitoController { 

    @FXML private TextField txtCpf;
    @FXML private DatePicker dpDataObito;
    
    private boolean okClicado = false;
    private Stage dialogStage;

    @FXML
    private void initialize() {
        CPFUtils.addMask(txtCpf);
        DateUtils.addMask(dpDataObito);
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isOkClicado() {
        return okClicado;
    }

    public ObitoEntity getObito() {
        return new ObitoEntity(
            0, // id será gerado pelo banco de dados
            dpDataObito.getValue(),
            0 // pacienteId deve ser definido posteriormente
        );
    }

    public String getCpf() {
        return txtCpf.getText();
    }

    @FXML
    private void handleSalvar() {
        if (validarEntrada()) {
            okClicado = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }

    private boolean validarEntrada() {
        String mensagemErro = "";
        String textoCpf = txtCpf.getText();
        String textoData = dpDataObito.getEditor().getText();

        if (txtCpf.getText() == null || txtCpf.getText().trim().isEmpty()) {
            mensagemErro += "CPF não informado!\n";
        } else if (!CPFUtils.isValidCPF(textoCpf)) {
            mensagemErro += "CPF inválido!\n";
        }

        if (dpDataObito.getValue() == null) {
            mensagemErro += "Data de óbito inválida ou não informada!\n";
        } else {
            if(!DateUtils.isBeforeOrEqualToday(textoData) || !DateUtils.isValidDate(textoData))
                mensagemErro += "Data inválida!\n";
        } 

        if (mensagemErro.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Campos inválidos");
            alert.setHeaderText("Por favor, corrija os campos inválidos");
            alert.setContentText(mensagemErro);
            alert.showAndWait();
            return false;
        }
    }

    public static class ObitoData {
        private final ObitoEntity obito;
        private final String cpf;
        
        public ObitoData(ObitoEntity obito, String cpf) {
            this.obito = obito;
            this.cpf = cpf;
        }
        
        public ObitoEntity getObito() {
            return obito;
        }
        
        public String getCpf() {
            return cpf;
        }
    }

    public static ObitoData showDialog(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(DlgObitoController.class.getResource("DlgObito.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Óbito");
            dialogStage.getIcons().add(new Image(DlgObitoController.class.getResourceAsStream("/images/obito.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(owner);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page));

            DlgObitoController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicado()) {
                return new ObitoData(controller.getObito(), controller.getCpf());
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}