package Views; 

import Uteis.*;
import Entities.PacienteEntity;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.layout.VBox;
import java.io.IOException;
import java.time.LocalDate;
import javafx.scene.image.Image;

public class DlgPacienteController {
    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private DatePicker dpDataNascimento;
    @FXML private TextField txtCidade;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Button btnSalvar;
    @FXML private Button btnCancelar;
    
    private Stage dialogStage;
    private boolean okClicked = false;

    @FXML
    private void initialize() {
        CPFUtils.addMask(txtCpf);
        NameUtils.addMask(txtNome, 80);
        NameUtils.addMask(txtCidade, 50);
        DateUtils.addMask(dpDataNascimento);

        cmbEstado.getItems().addAll(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO",
            "MA", "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI",
            "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO"
        );
    }

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }
    
    public boolean isOkClicked() {
        return okClicked;
    }
    
    public PacienteEntity getPaciente() {

        return new PacienteEntity(
            0, 
            txtNome.getText(),
            txtCpf.getText(),
            dpDataNascimento.getValue(),
            cmbEstado.getValue(),
            txtCidade.getText(),
            LocalDate.now() 
        );
    }
    
    @FXML
    private void handleSalvar() {
        if (isInputValid()) {
            okClicked = true;
            dialogStage.close();
        }
    }
    
    @FXML
    private void handleCancelar() {
        dialogStage.close();
    }
    
    private boolean isInputValid() {
        String errorMessage = "";

        if(txtCpf.getText().length() == 11) {
            String formattedCpf = txtCpf.getText();
            txtCpf.setText(CPFUtils.formatCPF(formattedCpf));
        }
        
        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            errorMessage += "Nome não informado!\n";
        } else if (!NameUtils.isValidName(txtNome.getText(), 80)) {
            errorMessage += "Nome inválido!\n";
        }
        
        if (txtCpf.getText() == null || txtCpf.getText().trim().isEmpty()) {
            errorMessage += "CPF não informado!\n";
        } else if (!CPFUtils.isValidCPF(txtCpf.getText())) {
            errorMessage += "CPF inválido!\n";
        }
        
        if (dpDataNascimento.getValue() == null) {
            errorMessage += "Data de nascimento não informada!\n";
        } else {
            String textoData = dpDataNascimento.getEditor().getText();
            if (!DateUtils.isValidDate(textoData)) {
                errorMessage += "Data de nascimento inválida!\n";
            } else if (DateUtils.getIdadeLocalDate(dpDataNascimento.getValue()) > 120) {
                errorMessage += "Data de nascimento inválida (idade > 120 anos)!\n";
            } else if (dpDataNascimento.getValue().isAfter(LocalDate.now())) {
                errorMessage += "Data de nascimento não pode ser futura!\n";
            }
        }
        
        if (txtCidade.getText() == null || txtCidade.getText().trim().isEmpty()) {
            errorMessage += "Cidade não informada!\n";
        } else if (!NameUtils.isValidName(txtCidade.getText(), 40)) {
            errorMessage += "Cidade inválida!\n";
        }
        
        if (cmbEstado.getValue() == null) {
            errorMessage += "Estado não informado!\n";
        }
        
        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Campos Inválidos");
            alert.setHeaderText("Por favor, corrija os campos inválidos");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
    
    public static PacienteEntity showDialog(Stage ownerStage) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(DlgPacienteController.class.getResource("DlgPaciente.fxml"));
            VBox page = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Paciente");
            dialogStage.getIcons().add(new Image(DlgPacienteController.class.getResourceAsStream("/images/cadastro.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page, 340, 340));
            
            DlgPacienteController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            
            dialogStage.showAndWait();
            
            if (controller.isOkClicked()) {
                return controller.getPaciente();
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static PacienteEntity showDialog(Stage ownerStage, PacienteEntity pacienteExistente) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(DlgPacienteController.class.getResource("DlgPaciente.fxml"));
            VBox page = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.setTitle("Editar Paciente");
            dialogStage.getIcons().add(new Image(DlgPacienteController.class.getResourceAsStream("/images/cadastro.png")));
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(ownerStage);
            dialogStage.setResizable(false);
            dialogStage.setScene(new Scene(page, 340, 340));
            
            DlgPacienteController controller = loader.getController();
            String cpfComFormatacao = CPFUtils.formatCPF(pacienteExistente.getCpf());
            controller.setDialogStage(dialogStage);
            
            controller.txtNome.setText(pacienteExistente.getNome());
            controller.txtCpf.setText(cpfComFormatacao);
            controller.txtCpf.setEditable(false); 
            controller.dpDataNascimento.setValue(pacienteExistente.getDataNascimento());
            controller.cmbEstado.setValue(pacienteExistente.getEstado());
            controller.txtCidade.setText(pacienteExistente.getCidade());
            
            dialogStage.showAndWait();
            
            if (controller.isOkClicked()) {

                return new PacienteEntity(
                    pacienteExistente.getId(), 
                    controller.txtNome.getText(),
                    pacienteExistente.getCpf(), 
                    controller.dpDataNascimento.getValue(),
                    controller.cmbEstado.getValue(),
                    controller.txtCidade.getText(),
                    pacienteExistente.getDataCadastro() 
                );
            }
            return null;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}