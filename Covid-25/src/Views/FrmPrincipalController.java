package Views;

import Uteis.*;
import Models.PieChartModel;
import Services.GerenciadorService;
import Entities.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.PieChart;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.fxml.FXMLLoader;
import java.io.IOException;
import javafx.scene.layout.VBox;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.io.FileNotFoundException;
import java.time.format.DateTimeParseException;
import java.util.Optional;

public class FrmPrincipalController {

    @FXML private BorderPane rootPane;
    @FXML private MenuButton menuInserirEditar;
    @FXML private MenuButton menuRemover;
    @FXML private MenuButton menuImportar;
    @FXML private Button btnListar;
    @FXML private Button btnZerar;
    @FXML private Button btnSobre;
    @FXML private PieChart statusPacientesChart;
    @FXML private StackPane chartPane;

    @FXML
    private void initialize() {
        atualizarGrafico();
    }

    private void atualizarGrafico() {
    
        PieChartModel dados = gerson.buscarDadosGrafico();
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
            new PieChart.Data("Não Testados", dados.getNaoTestados()),
            new PieChart.Data("Testados Negativo", dados.getTestadosNegativo()),
            new PieChart.Data("Testados Positivo", dados.getTestadosPositivo()),
            new PieChart.Data("Óbitos", dados.getObitos())
        );
        
        statusPacientesChart.setData(pieChartData);
        
        statusPacientesChart.setTitle("Distribuição de Pacientes");
        statusPacientesChart.setLegendVisible(true);
        statusPacientesChart.setClockwise(true);
        statusPacientesChart.setLabelsVisible(true);
    }

    
    private final GerenciadorService gerson = new GerenciadorService();

    @FXML 
    private void onInserirPaciente() { 
        PacienteEntity paciente = DlgPacienteController.showDialog((Stage) rootPane.getScene().getWindow());

        if (paciente != null) {
            try {
                gerson.inserirPaciente(paciente);
                mostrarInfo("Paciente cadastrado com sucesso!");
                atualizarGrafico();

            } catch (SQLException e) {
                mostrarErro(e.getMessage());
            }
        }
    }

    @FXML
    private void onInserirTeste() {
        DlgTesteController.TesteData testeData = DlgTesteController.showDialog((Stage) rootPane.getScene().getWindow());
        
        if (testeData != null) {
            try {
                String cpf = testeData.getCpf();
                TesteEntity teste = testeData.getTeste();

                if (gerson.pacienteTemTeste(cpf)) {
                    boolean confirmado = mostrarConfirmacao(
                        "Paciente já testado",
                        "Este paciente já possui um teste cadastrado. Deseja atualizar?");
                    
                    if (!confirmado) {
                        return;
                    }
                }

                gerson.inserirOuAtualizarTeste(teste, cpf);
                mostrarInfo(testeData.getTeste().getId() == 0 ? 
                    "Teste cadastrado com sucesso!" : "Teste atualizado com sucesso!");
                atualizarGrafico();

            } catch (SQLException e) {
                mostrarErro(e.getMessage());
            }
        }
    }

    @FXML 
    private void onInserirObito() { 
        DlgObitoController.ObitoData obitoData = DlgObitoController.showDialog((Stage) rootPane.getScene().getWindow());
    
        if (obitoData != null) {
            ObitoEntity obito = obitoData.getObito();
            String cpf = obitoData.getCpf();

            try {
                gerson.inserirObito(obito, cpf);
                mostrarInfo("Óbito registrado com sucesso!");
                atualizarGrafico();
            } catch (SQLException e) {
                mostrarErro(e.getMessage());
            }
        }
            
    }
    
    @FXML 
    private void onEditarPaciente() {
        String cpf = DlgBuscarController.showDialog((Stage) rootPane.getScene().getWindow());
        if (cpf == null) return;

        try {
            PacienteEntity paciente = gerson.buscarPacientePorCpf(cpf);
            PacienteEntity pacienteEditado = DlgPacienteController.showDialog(
            (Stage) rootPane.getScene().getWindow(),
            paciente
            );

            if (pacienteEditado != null) {
                gerson.atualizarPaciente(pacienteEditado);
                mostrarInfo("Paciente atualizado com sucesso!");
                atualizarGrafico();
            }
            
        } catch (SQLException e) {
            mostrarErro(e.getMessage());
        } 
    }

    @FXML
    private void onRemoverPaciente() {
        try {
            String cpf = DlgBuscarController.showDialog((Stage) rootPane.getScene().getWindow());
            if (cpf != null) {
                gerson.removerPaciente(cpf);
                mostrarInfo("Paciente removido com sucesso!");
                atualizarGrafico();
            }
        } catch (SQLException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void onRemoverTeste() throws Exception { 
        try {
            String cpf = DlgBuscarController.showDialog((Stage) rootPane.getScene().getWindow());
            if (cpf != null ) {
                gerson.removerTestePorCpf(cpf);
                mostrarInfo("Teste removido com sucesso!");
                atualizarGrafico();
            }
        } catch (SQLException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML 
    private void onRemoverObto() throws Exception { 
        try {
            String cpf = DlgBuscarController.showDialog((Stage) rootPane.getScene().getWindow());
            if (cpf != null ) {
                gerson.removerObitoPorCpf(cpf);
                mostrarInfo("Obito removido com sucesso!");
                atualizarGrafico();
            }
        } catch (SQLException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML 
    private void onImportarPacientes() {
        importarDados("pacientes");
    }

    @FXML 
    private void onImportarTestes() {
        importarDados("testes");
    }

    @FXML 
    private void onImportarObtos() {
        importarDados("obitos");
    }

    private void importarDados(String tipo) {
        File arquivo = DlgImportController.showDialog((Stage) rootPane.getScene().getWindow());
        
        if (arquivo != null) {
            try {
                int registrosImportados = 0;
                String mensagem = "";
                
                switch (tipo.toLowerCase()) {
                    case "pacientes": {
                        registrosImportados = gerson.importarPacientesDeTxt(arquivo);
                        mensagem = registrosImportados + " pacientes importados com sucesso!";
                        break;
                    }
                    case "testes": {
                        registrosImportados = gerson.importarTestesDeTxt(arquivo);
                        mensagem = registrosImportados + " testes importados com sucesso!";
                        break;
                    }
                    case "obitos": {
                        registrosImportados = gerson.importarObitosDeTxt(arquivo);
                        mensagem = registrosImportados + " óbitos importados com sucesso!";
                        break;
                    }
                    default: {
                        mensagem = "Tipo de importação não reconhecido!";
                        break;
                    }
                }
                
                mostrarInfo(mensagem);
                atualizarGrafico();
                
            } catch (FileNotFoundException e) {
                mostrarErro("Arquivo não encontrado: " + e.getMessage());
            } catch (IOException e) {
                mostrarErro("Erro ao ler o arquivo: " + e.getMessage());
            } catch (SQLException e) {
                mostrarErro("Erro no banco de dados: " + e.getMessage());
            } catch (DateTimeParseException e) {
                mostrarErro("Formato de data inválido no arquivo: " + e.getMessage());
            } catch (NumberFormatException e) {
                mostrarErro("Formato numérico inválido no arquivo: " + e.getMessage());
            } catch (Exception e) {
                mostrarErro("Erro inesperado: " + e.getMessage());
            }
        }
    }
     
    @FXML 
    private void onListar() { 
        FiltroEntity filtro = DlgFiltrarController.showDialog((Stage) rootPane.getScene().getWindow());
        
        if (filtro != null) {
            try {
                List<PacienteEntity> pacientes = gerson.listarPacientes(filtro);
                StringBuilder conteudo = new StringBuilder();
                
                conteudo.append("----- RELATÓRIO DE PACIENTES COVID-25 -----------------\n\n");
                conteudo.append("Filtros aplicados:\n");
                conteudo.append("Nome: ").append(filtro.getNome() != null ? filtro.getNome() : "Todos").append("\n");
                conteudo.append("CPF: ").append(filtro.getCpf() != null ? filtro.getCpf() : "Todos").append("\n");
                conteudo.append("Idade: ").append(filtro.getMinIdade() != null ? filtro.getMinIdade() : "0");
                conteudo.append(" a ").append(filtro.getMaxIdade() != null ? filtro.getMaxIdade() : "100+").append(" anos\n");
                conteudo.append("Status: ").append(filtro.getStatus() != null ? filtro.getStatus() : "Todos").append("\n\n");
                
                conteudo.append("----- RESULTADOS --------------------------------------\n\n");

                if (pacientes == null || pacientes.isEmpty()) {
                    conteudo.append("Nenhum paciente encontrado com os filtros aplicados.\n");
                } else {
                    int contador = 1;
                    int positivos = 0;
                    int negativos = 0;
                    int naoTestados = 0;
                    int obitos = 0;
                    
                    for (PacienteEntity paciente : pacientes) {
                        String status = gerson.obterStatusPaciente(paciente.getId());
                        
                        if (status.startsWith("Testado positivo")) positivos++;
                        else if (status.startsWith("Testado negativo")) negativos++;
                        else if (status.startsWith("Não testado")) naoTestados++;
                        else if (status.startsWith("Óbito")) obitos++;
                        
                        String dataNascStr = DateUtils.formatDate(paciente.getDataNascimento().toString());
                        String dataCadastroStr = DateUtils.formatDate(paciente.getDataCadastro().toString());
                        int idade = DateUtils.getIdadeLocalDate(paciente.getDataNascimento());
                        
                        conteudo.append(contador++).append(". ").append(paciente.getNome()).append("\n")
                            .append("   CPF: ").append(CPFUtils.formatCPF(paciente.getCpf())).append("\n")
                            .append("   Nascimento: ").append(dataNascStr != null ? dataNascStr : "Data inválida")
                            .append(" (").append(idade).append(" anos)\n")
                            .append("   Localidade: ").append(paciente.getCidade()).append("/").append(paciente.getEstado()).append("\n")
                            .append("   Cadastrado em: ").append(dataCadastroStr != null ? dataCadastroStr : "Data inválida").append("\n")
                            .append("   Status: ").append(status).append("\n\n");
                    }
                    
                    conteudo.append("--------------------------------------------------------------------------------\n")
                        .append("Total de pacientes: ").append(pacientes.size()).append("\n")
                        .append("(").append(positivos).append(positivos != 1 ? " positivos" : " positivo")
                        .append(", ").append(negativos).append(negativos != 1 ? " negativos" : " negativo")
                        .append(", ").append(naoTestados).append(naoTestados != 1 ? " não testados" : " não testado")
                        .append(", ").append(obitos).append(obitos != 1 ? " óbitos" : " óbito").append(")\n");
                }
                
                DlgListarController.showDialog((Stage) rootPane.getScene().getWindow(), conteudo.toString());
                
            } catch (SQLException e) {
                mostrarErro("Erro ao buscar pacientes: " + e.getMessage());
            }
        }
    }

    @FXML 
    private void onZerar() {
        try {
            boolean confirmado = mostrarConfirmacao(
                "CONFIRMAR EXCLUSÃO TOTAL",
                "ATENÇÃO: Esta ação irá:\n" +
                "• Apagar TODOS os registros cadastrados\n" +
                "• Remover todos os pacientes, testes e obitos\n" +
                "Esta operação é IRREVERSÍVEL. Deseja continuar?");
                
            if (confirmado) {
                gerson.zerarRegistros();
                mostrarInfo("Registros excluídos com sucesso!");
                atualizarGrafico();
            }
        }
        catch(Exception e) {
            mostrarErro("Não foi possível completar a operação:\n" + e.getMessage());
        }
    }

    @FXML 
    private void onSobre() { 
        DlgSobreController.showDialog((Stage) rootPane.getScene().getWindow());
    }
    
    private void mostrarInfo(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informação");
        alert.setHeaderText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String mensagem) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setTitle("Erro");
        error.setHeaderText(mensagem);
        error.showAndWait();
    }

    private boolean mostrarConfirmacao(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        
        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == ButtonType.OK;
    }

}