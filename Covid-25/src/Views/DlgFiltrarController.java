package Views;

import Entities.FiltroEntity;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import Uteis.CPFUtils;
import Uteis.NameUtils;
import javafx.scene.image.Image;
import javafx.scene.input.KeyEvent;

public class DlgFiltrarController {

    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtMinIdade;
    @FXML private TextField txtMaxIdade;
    @FXML private TextField txtAno;
    @FXML private TextField txtMes;
    @FXML private ComboBox<String> comboStatus;
    
    private boolean okClicado = false;
    private Stage dialogStage;

    @FXML
    private void initialize() {
        NameUtils.addMask(txtNome, 80);
        addDigitMask(txtMinIdade, 2);
        addDigitMask(txtMaxIdade, 2);
        addDigitMask(txtAno, 3);
        addDigitMask(txtMes, 1);
        CPFUtils.addMask(txtCpf);
        comboStatus.getItems().addAll("Nao testado", "Testado negativo", "Testado positivo", "Obito");
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public boolean isOkClicado() {
        return okClicado;
    }

    public FiltroEntity getFiltros() {
        return new FiltroEntity(
            txtNome.getText(),
            txtCpf.getText(),
            parseInteger(txtMinIdade.getText()),
            parseInteger(txtMaxIdade.getText()),
            parseInteger(txtAno.getText()),
            parseInteger(txtMes.getText()),
            comboStatus.getValue()
        );
    }

    private Integer parseInteger(String value) {
        try {
            return value.isEmpty() ? null : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @FXML
    private void handleAplicar() {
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

        if (!txtNome.getText().isEmpty() && !NameUtils.isValidName(txtNome.getText(), 80)) {
            mensagemErro += "Nome inválido!\n";
        }

        if (!textoCpf.isEmpty() && !CPFUtils.isValidCPFPart(textoCpf)) {
            mensagemErro += "CPF inválido!\n";
        }

        if (!txtMinIdade.getText().isEmpty() && !isInteger(txtMinIdade.getText())) {
            mensagemErro += "Idade mínima deve ser um número!\n";
        }

        if (!txtMaxIdade.getText().isEmpty() && !isInteger(txtMaxIdade.getText())) {
            mensagemErro += "Idade máxima deve ser um número!\n";
        }

        if (!txtAno.getText().isEmpty() && !isInteger(txtAno.getText())) {
            mensagemErro += "Ano deve ser um número!\n";
        }

        if (!txtMes.getText().isEmpty()) {
            if (!isInteger(txtMes.getText())) {
                mensagemErro += "Mês deve ser um número!\n";
            } else {
                int mes = Integer.parseInt(txtMes.getText());
                if (mes < 1 || mes > 12) {
                    mensagemErro += "Mês deve estar entre 1 e 12!\n";
                }
            }
        }

        if (mensagemErro.isEmpty()) {
            return true;
        } 
        else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Campos inválidos");
            alert.setHeaderText("Por favor, corrija os campos inválidos");
            alert.setContentText(mensagemErro);
            alert.showAndWait();
            return false;
        }
    }

    private boolean isInteger(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static FiltroEntity showDialog(Stage owner) {
        try {
            FXMLLoader loader = new FXMLLoader(DlgFiltrarController.class.getResource("DlgFiltrar.fxml"));
            VBox page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Filtrar Registros");
            dialogStage.getIcons().add(new Image(DlgFiltrarController.class.getResourceAsStream("/images/filter.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.setResizable(false);
            dialogStage.initOwner(owner);
            dialogStage.setScene(new Scene(page));

            DlgFiltrarController controller = loader.getController();
            controller.setDialogStage(dialogStage);

            dialogStage.showAndWait();

            if (controller.isOkClicado()) {
                return controller.getFiltros();
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void addDigitMask(TextField textField, int max) {

        textField.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            if (!"0123456789".contains(event.getCharacter())) {
                event.consume();
                return;
            }

            if (textField.getText().length() > max) {
                event.consume();
                return;
                }
                }); 
    } 
}