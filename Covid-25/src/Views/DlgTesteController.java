package Views;

import Entities.TesteEntity;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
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

public class DlgTesteController { 

    @FXML private TextField txtCpf;
    @FXML private DatePicker dpDataTeste;
    @FXML private ComboBox<String> comboResultado;
    
    private boolean okClicado = false;
    private Stage dialogStage;

    @FXML
    private void initialize() {
        CPFUtils.addMask(txtCpf);
        comboResultado.getItems().addAll("positivo", "negativo");
        DateUtils.addMask(dpDataTeste);
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isOkClicado() {
        return okClicado;
    }

    public TesteEntity getTeste() {
        return new TesteEntity(
            0, 
            dpDataTeste.getValue(),
            comboResultado.getValue().equals("positivo"),
            0 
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
        String textoData = dpDataTeste.getEditor().getText();

        if (txtCpf.getText() == null || txtCpf.getText().trim().isEmpty()) {
            mensagemErro += "CPF não informado!\n";
        } else if (!CPFUtils.isValidCPF(textoCpf)) {
            mensagemErro += "CPF inválido!\n";
        }

        if (dpDataTeste.getValue() == null ) {
            mensagemErro += "Data de teste inválida ou não informada!\n"; 
        } else if (!DateUtils.isBeforeOrEqualToday(textoData) || !DateUtils.isValidDate(textoData)) {
            mensagemErro += "Data inválida!\n";
        }

        if (comboResultado.getValue() == null) {
            mensagemErro += "Resultado não informado!\n";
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

    public static class TesteData {
        private final TesteEntity teste;
        private final String cpf;
        
        public TesteData(TesteEntity teste, String cpf) {
            this.teste = teste;
            this.cpf = cpf;
        }
        
        public TesteEntity getTeste() {
            return teste;
        }
        
        public String getCpf() {
            return cpf;
        }
    }

    public static TesteData showDialog(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(DlgTesteController.class.getResource("DlgTeste.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Teste");
            dialogStage.getIcons().add(new Image(DlgTesteController.class.getResourceAsStream("/images/teste.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(owner);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page));

            DlgTesteController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicado()) {
                return new TesteData(controller.getTeste(), controller.getCpf());
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}