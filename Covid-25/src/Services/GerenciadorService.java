package Services;

import Uteis.*;
import javafx.scene.control.Alert;
import Repositories.*;
import Entities.*;
import java.sql.SQLException;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.FileNotFoundException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import Models.PieChartModel;
import Models.CpfLinhaModel;
import java.util.Scanner;

public class GerenciadorService {
    private final PacienteRepository pacienteRepository;
    private final TesteRepository testeRepository;
    private final ObitoRepository obitoRepository;

    public GerenciadorService() {
        this.pacienteRepository = new PacienteRepository();
        this.testeRepository = new TesteRepository();
        this.obitoRepository = new ObitoRepository();
    }

    public void inserirPaciente(PacienteEntity paciente) throws SQLException {     
        try {
            String cpf = CPFUtils.getPlainText(paciente.getCpf());
            paciente.setCpf(cpf);
            pacienteRepository.inserir(paciente);
                
        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) { 
                throw new SQLException("CPF já cadastrado no sistema.");
            }
            throw new SQLException("Falha ao cadastrar paciente: " + e.getMessage());
        } 
    }

    public PacienteEntity buscarPacientePorCpf(String cpf) throws SQLException {
        try {
            String cpfNumerico = CPFUtils.getPlainText(cpf);
            
            PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpfNumerico);
            
            if (paciente == null) {
                throw new SQLException("CPF: " + cpf + " não encontrado.");
            }
            return paciente;
            
        } catch (SQLException e) {
            throw e; 
        }
    }

    public void atualizarPaciente(PacienteEntity paciente) throws SQLException {
        try {
            String cpf = CPFUtils.getPlainText(paciente.getCpf());
            paciente.setCpf(cpf);
            
            pacienteRepository.atualizar(paciente); 
            
        } catch (SQLException e) {
            
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                throw new SQLException("CPF cadastrado para outro paciente.");
            }
            throw new SQLException("Falha ao atualizar paciente: " + e.getMessage());
        }
    }

    public void removerPaciente(String cpf) throws SQLException {
        try {
            String cpfNumerico = CPFUtils.getPlainText(cpf);
            
            PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpfNumerico);
            if (paciente == null) {
                throw new SQLException("CPF " + cpf + " não encontrado.");
            }
            
            testeRepository.removerPorCpf(cpfNumerico);
            obitoRepository.removerPorCpf(cpfNumerico);
            pacienteRepository.removerPorCpf(cpfNumerico);
            
        } catch (SQLException e) {
            throw new SQLException("Falha ao remover paciente: " + e.getMessage());
        }
    }

     public void inserirOuAtualizarTeste(TesteEntity teste, String cpf) throws SQLException {
        try {
            cpf = CPFUtils.getPlainText(cpf);
            PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
            LocalDate dataAtual = LocalDate.now();

            if (paciente == null) {
                throw new SQLException("Paciente não cadastrado.");
            }

            if (verificarObito(paciente.getId())) {
                throw new SQLException("Paciente cadastrado com óbito.");
            }

            if (teste.getDataTeste().isBefore(paciente.getDataNascimento())) {
                throw new SQLException("Data do teste não pode ser anterior à data de nascimento do paciente.");
            }
            
            if (teste.getDataTeste().isAfter(dataAtual)) {
                throw new SQLException("Data do teste não pode ser posterior à data atual.");
            }

            TesteEntity testeExistente = buscarUltimoTeste(paciente.getId());
            
            if (testeExistente == null) {
                teste.setPacienteId(paciente.getId());
                testeRepository.inserir(teste);
            } else {
                testeExistente.setDataTeste(teste.getDataTeste());
                testeExistente.setResultado(teste.getResultado());
                testeRepository.atualizar(testeExistente);
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("FOREIGN KEY constraint failed")) {
                throw new SQLException("Paciente não cadastrado.");
            }
            throw e; 
        }
    }

    public boolean pacienteTemTeste(String cpf) throws SQLException {
        cpf = CPFUtils.getPlainText(cpf);
        PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
        if (paciente == null) return false;
        
        return buscarUltimoTeste(paciente.getId()) != null;
    }

    public TesteEntity buscarTeste(String cpf) throws SQLException {
        try {
            cpf = CPFUtils.getPlainText(cpf);
            PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
            
            if (paciente == null) {
                throw new SQLException("Paciente não cadastrado.");
            }
            
            if (verificarObito(paciente.getId())) {
                throw new SQLException("Paciente cadastrado com óbito.");
            }
            
            return testeRepository.buscarUltimoPorPacienteId(paciente.getId());
            
        } catch (SQLException e) {
            if (e.getMessage().contains("FOREIGN KEY constraint failed")) {
                throw new SQLException("Paciente não cadastrado.");
            }
            throw new SQLException("Falha ao buscar teste: " + e.getMessage());
        }
    }

    public void removerTestePorCpf(String cpf) throws Exception {
        try {
            String cpfNumerico = CPFUtils.getPlainText(cpf);
            TesteEntity teste = testeRepository.buscarPorCpf(cpfNumerico);
            
            if (teste == null) {
                throw new SQLException("CPF " + cpf + " não encontrado.");
            }
            testeRepository.removerPorCpf(cpfNumerico);
        } catch (SQLException e) {
            throw new SQLException("Falha ao remover teste: " + e.getMessage());
        }
    }

    public void inserirObito(ObitoEntity obito, String cpf) throws SQLException {
        try {
            cpf = CPFUtils.getPlainText(cpf);
            LocalDate dataAtual = LocalDate.now();

            PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);

            if (paciente == null) {
                throw new SQLException("Paciente não cadastrado.");
            }

            if (verificarObito(paciente.getId())) {
                throw new SQLException("Paciente já cadastrado com óbito.");
            }

            if (obito.getDataObito().isBefore(paciente.getDataNascimento())) {
                throw new SQLException("Data do óbito não pode ser anterior à data de nascimento do paciente.");
            }
            
            if (obito.getDataObito().isAfter(dataAtual)) {
                throw new SQLException("Data do óbito não pode ser posterior à data atual.");
            }

            TesteEntity testeExistente = buscarUltimoTeste(paciente.getId());
            if (testeExistente != null) {
                testeRepository.removerPorCpf(cpf);
            }

            obito.setPacienteId(paciente.getId());
            obitoRepository.inserir(obito);

        } catch (SQLException e) {
            if (e.getMessage().contains("FOREIGN KEY constraint failed")) { 
                throw new SQLException("Paciente não cadastrado.");
            }
            throw new SQLException("Falha ao registrar óbito: " + e.getMessage());
        } 
    }

    public void removerObitoPorCpf(String cpf) throws Exception {
        try {
            String cpfNumerico = CPFUtils.getPlainText(cpf);
            ObitoEntity obito = obitoRepository.buscarPorCpf(cpfNumerico);
            
            if (obito == null) {
                throw new SQLException("CPF " + cpf + " não encontrado.");
            }
            obitoRepository.removerPorCpf(cpfNumerico);
        } catch (SQLException e) {
            throw new SQLException("Falha ao remover obito: " + e.getMessage());
        }
    }

    public boolean verificarObito(int pacienteId) throws SQLException {
        return obitoRepository.buscarPorPacienteId(pacienteId) != null;
    }

    public PieChartModel buscarDadosGrafico() {
        int obitos = obitoRepository.count();
        int testadosPositivo = testeRepository.countPositivos();
        int testadosNegativo = testeRepository.countNegativos();
        int naoTestados = pacienteRepository.count() - (obitos + testadosPositivo + testadosNegativo);

        return new PieChartModel(obitos, naoTestados, testadosPositivo, testadosNegativo);
    }

    public List<PacienteEntity> listarPacientes(FiltroEntity filtro) throws SQLException {
        return pacienteRepository.listarComFiltros(
            filtro.getNome(),
            filtro.getCpf(),
            filtro.getMinIdade(),
            filtro.getMaxIdade(),
            filtro.getAno(),       
            filtro.getMes(), 
            filtro.getStatus()
        );
    }

    public String obterStatusPaciente(int pacienteId) throws SQLException {
        ObitoEntity obito = obitoRepository.buscarPorPacienteId(pacienteId);

        if (obito != null) {
            return String.format("Óbito em %s", DateUtils.formatDate(obito.getDataObito().toString()));
        }
        
        TesteEntity ultimoTeste = buscarUltimoTeste(pacienteId);

        if (ultimoTeste != null) {
            return String.format("%s em %s", ultimoTeste.getResultado() ? "Testado positivo" : "Testado negativo", 
                                    DateUtils.formatDate(ultimoTeste.getDataTeste().toString()));
        }
        
        return "Não testado";
    }
    
    public TesteEntity buscarUltimoTeste(int pacienteId) throws SQLException {
        return testeRepository.buscarUltimoPorPacienteId(pacienteId);
    }

    private int getLinhaPorCpf(List<CpfLinhaModel> lista, String cpf) {
        for(CpfLinhaModel model : lista) {
            if(model.getCpf().equals(cpf))
                return model.getLinha();
        }
        return -1;
    }

    public int importarPacientesDeTxt(File arquivo) throws Exception {
        int lin = 0;
        int registrosImportados = 0;
        List<PacienteEntity> listaPacientes = new ArrayList<>();
        List<CpfLinhaModel> listaCpf = new ArrayList<>();

        try (Scanner sc = new Scanner(arquivo)) {
            while(sc.hasNextLine()) {
                lin++;
                String linha = sc.nextLine().trim();
                
                if(!linha.isEmpty()) {
                
                    PacienteEntity paciente = new PacienteEntity();
                    paciente.setId(0);
                    
                    if(!NameUtils.isValidName(linha, 80)) {
                        throw new Exception(String.format("Nome inválido: %s\nLinha: %d", linha, lin));
                    }
                    paciente.setNome(linha);
                    
                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado CPF\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaCpf = sc.nextLine().trim();
                    String cpf = CPFUtils.getPlainText(linhaCpf);
                    linhaCpf = CPFUtils.formatCPF(linhaCpf);
                    
                    if(!CPFUtils.isValidCPF(linhaCpf)) {
                        throw new Exception(String.format("CPF inválido: %s\nLinha: %d", linhaCpf, lin));
                    }
                    if(pacienteRepository.buscarPorCpf(cpf) != null) {
                        throw new Exception(String.format("CPF '%s' já cadastrado.\nLinha: %d", linhaCpf, lin));
                    }
                    if(getLinhaPorCpf(listaCpf, cpf) > 0) {
                        int lin1 = getLinhaPorCpf(listaCpf, cpf); 
                        throw new Exception(String.format("CPF '%s' duplicado.\nLinhas: %d e %d", linhaCpf, lin1, lin));
                    }
                    paciente.setCpf(cpf);
                    listaCpf.add(new CpfLinhaModel(cpf, lin));
                    
                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado data de nascimento\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaData = sc.nextLine().trim();
                    if(!DateUtils.isValidDate(linhaData) || !DateUtils.isBeforeOrEqualToday(linhaData) || DateUtils.getIdade(linhaData) > 120) {
                        throw new Exception(String.format("Data '%s' inválida.\nLinha: %d", linhaData, lin));
                    }
                    paciente.setDataNascimento(DateUtils.stringToLocalDate(linhaData));
                    
                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado cidade/estado\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaCidadeEstado = sc.nextLine().trim();
                    String[] partes = linhaCidadeEstado.split("/");
                    
                    if(partes.length != 2) {
                        throw new Exception(String.format("Formato inválido! Esperado cidade/estado\nLinha: %d", lin));
                    }
                    String cidade = partes[0].trim();
                    String estado = partes[1].trim().toUpperCase();
                    
                    if(!NameUtils.isValidName(cidade, 40)) {
                        throw new Exception(String.format("Cidade inválida: %s\nLinha: %d", cidade, lin));
                    }
                    if(!NameUtils.isValidEstado(estado)) {
                        throw new Exception(String.format("Estado inválido: %s\nLinha: %d\nExemplo válido: RJ", estado, lin));
                    }
                    
                    paciente.setCidade(cidade);
                    paciente.setEstado(estado);
                    paciente.setDataCadastro(LocalDate.now());
                    listaPacientes.add(paciente);
                } 
            }
            
            if(!listaPacientes.isEmpty()) {
                for(CpfLinhaModel model : listaCpf) {
                    String cpf = model.getCpf();
                    PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
                    if(paciente != null && buscarUltimoTeste(paciente.getId()) != null) {
                        testeRepository.removerPorCpf(cpf);
                    }
                }
            
                registrosImportados = pacienteRepository.inserirEmLote(listaPacientes);
            }
            return registrosImportados;
        }
    } 

    public int importarTestesDeTxt(File arquivo) throws Exception {
        int lin = 0;
        int indice = 0;
        int qtd = 0;
        int registrosImportados = 0;
        List<TesteEntity> listaInsercoes = new ArrayList<>();
        List<TesteEntity> listaAtualizacoes = new ArrayList<>();
        List<CpfLinhaModel> listaCpf = new ArrayList<>();

        try (Scanner sc = new Scanner(arquivo)) {
            while(sc.hasNextLine()) {
                lin++;
                String linhaCpf = sc.nextLine().trim();
                
                if(!linhaCpf.isEmpty()) {
                    String cpf = CPFUtils.getPlainText(linhaCpf);
                    linhaCpf = CPFUtils.formatCPF(linhaCpf);

                    if(!CPFUtils.isValidCPF(linhaCpf)) {
                        throw new Exception(String.format("CPF inválido: %s\nLinha: %d", linhaCpf, lin));
                    }

                    PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
                    if(paciente == null) {
                        throw new Exception(String.format("CPF '%s' não encontrado na base de pacientes.\nLinha: %d", linhaCpf, lin));
                    }

                    if(verificarObito(paciente.getId())) {
                        throw new Exception(String.format("CPF '%s' possui cadastrado de óbito - teste não pode ser importado.\nLinha: %d", linhaCpf, lin));
                    }

                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado data do teste\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaData = sc.nextLine().trim();

                    if(!DateUtils.isValidDate(linhaData) || !DateUtils.isBeforeOrEqualToday(linhaData)) {
                        throw new Exception(String.format("Data do teste '%s' inválida.\nLinha: %d", linhaData, lin));
                    }

                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado resultado do teste\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaResultado = sc.nextLine().trim();

                    if(!linhaResultado.equalsIgnoreCase("positivo") && !linhaResultado.equalsIgnoreCase("negativo")) {
                        throw new Exception(String.format("Resultado inválido: '%s'\nEsperado: 'positivo' ou 'negativo'.\nLinha: %d", linhaResultado, lin));
                    }

                    TesteEntity testeExistente = buscarTeste(cpf);

                    if(testeExistente != null) {
                        TesteEntity teste = new TesteEntity(); 
                        teste.setId(testeExistente.getId());
                        teste.setPacienteId(paciente.getId());
                        teste.setDataTeste(DateUtils.stringToLocalDate(linhaData));
                        teste.setResultado(linhaResultado.equalsIgnoreCase("positivo"));
                        listaAtualizacoes.add(teste);

                    } else if(getLinhaPorCpf(listaCpf, cpf) >= 0) {
                        int ind = getLinhaPorCpf(listaCpf, cpf);
                        TesteEntity teste = listaInsercoes.get(ind);
                        teste.setDataTeste(DateUtils.stringToLocalDate(linhaData));
                        teste.setResultado(linhaResultado.equalsIgnoreCase("positivo"));
                        qtd++;
                    }
                    else {
                        TesteEntity teste = new TesteEntity();
                        teste.setId(0); 
                        teste.setPacienteId(paciente.getId());
                        teste.setDataTeste(DateUtils.stringToLocalDate(linhaData));
                        teste.setResultado(linhaResultado.equalsIgnoreCase("positivo"));
                        listaInsercoes.add(teste);
                        listaCpf.add(new CpfLinhaModel(cpf, indice));
                        indice++;
                        qtd++;
                    }
                }
            }

            if(!listaInsercoes.isEmpty()) {
                registrosImportados += qtd;
                testeRepository.inserirEmLote(listaInsercoes);
            }
            if(!listaAtualizacoes.isEmpty()) {
                registrosImportados += testeRepository.atualizarEmLote(listaAtualizacoes);
            }

            return registrosImportados;
        }
    }


    public int importarObitosDeTxt(File arquivo) throws Exception {
        int lin = 0;
        int registrosImportados = 0;
        List<ObitoEntity> listaObitos = new ArrayList<>();
        List<CpfLinhaModel> listaCpf = new ArrayList<>();

        try (Scanner sc = new Scanner(arquivo)) {
            while(sc.hasNextLine()) {
                lin++;
                String linhaCpf = sc.nextLine().trim();
                
                if(!linhaCpf.isEmpty()) {
                    ObitoEntity obito = new ObitoEntity();
                    obito.setId(0);
                    
                    String cpf = CPFUtils.getPlainText(linhaCpf);
                    linhaCpf = CPFUtils.formatCPF(linhaCpf);
                    
                    if(!CPFUtils.isValidCPF(linhaCpf)) {
                        throw new Exception(String.format("CPF inválido: %s\nLinha: %d", linhaCpf, lin));
                    }
                    
                    PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
                    if(paciente == null) {
                        throw new Exception(String.format("CPF '%s' não encontrado na base de pacientes.\nLinha: %d", linhaCpf, lin));
                    }
                    
                    if(getLinhaPorCpf(listaCpf, cpf) > 0) {
                        int lin1 = getLinhaPorCpf(listaCpf, cpf); 
                        throw new Exception(String.format("CPF '%s' duplicado no arquivo.\nLinhas: %d e %d", linhaCpf, lin1, lin));
                    }

                    if(verificarObito(paciente.getId())) {
                        throw new Exception(String.format("CPF '%s' já possui óbito cadastrado.\nLinha: %d", linhaCpf, lin));
                    }

                    obito.setPacienteId(paciente.getId());
                    listaCpf.add(new CpfLinhaModel(cpf, lin));
                    
                    if(!sc.hasNextLine()) {
                        throw new Exception(String.format("Arquivo incompleto - esperado data do óbito\nLinha: %d", lin));
                    }
                    lin++;
                    String linhaData = sc.nextLine().trim();
                    
                    if(!DateUtils.isValidDate(linhaData) || !DateUtils.isBeforeOrEqualToday(linhaData)) {
                        throw new Exception(String.format("Data do óbito '%s' inválida.\nLinha: %d", linhaData, lin));
                    }
                    
                    obito.setDataObito(DateUtils.stringToLocalDate(linhaData));
                    listaObitos.add(obito);
                } 
            }
            
            if(!listaObitos.isEmpty()) {
                for(CpfLinhaModel model : listaCpf) {
                    String cpf = model.getCpf();
                    PacienteEntity paciente = pacienteRepository.buscarPorCpf(cpf);
                    if(paciente != null && buscarUltimoTeste(paciente.getId()) != null) {
                        testeRepository.removerPorCpf(cpf);
                    }
                }

                registrosImportados = obitoRepository.inserirEmLote(listaObitos);
            }
            return registrosImportados;
        }
    }

    public void zerarRegistros() throws SQLException {
        testeRepository.zerar();
        obitoRepository.zerar();
        pacienteRepository.zerar(); 
    }
}