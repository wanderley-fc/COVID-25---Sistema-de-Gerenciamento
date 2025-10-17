package Repositories;

import Entities.PacienteEntity;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import Uteis.CPFUtils;

public class PacienteRepository extends SQLiteBaseRepository {
    
    public void inserir(PacienteEntity paciente) throws SQLException {
        String sql = "INSERT INTO paciente (nome, cpf, data_nascimento, estado, cidade, data_cadastro) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, paciente.getNome());
            pstmt.setString(2, paciente.getCpf());
            pstmt.setString(3, paciente.getDataNascimento().toString());
            pstmt.setString(4, paciente.getEstado());
            pstmt.setString(5, paciente.getCidade());
            pstmt.setString(6, paciente.getDataCadastro().toString());
            
            pstmt.executeUpdate();
        }
    }

    public void atualizar(PacienteEntity paciente) throws SQLException {
        String sql = "UPDATE paciente SET nome = ?, data_nascimento = ?, estado = ?, cidade = ? WHERE cpf = ?";

        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, paciente.getNome());
            pstmt.setString(2, paciente.getDataNascimento().toString());
            pstmt.setString(3, paciente.getEstado());
            pstmt.setString(4, paciente.getCidade());
            pstmt.setString(5, paciente.getCpf());
            
            pstmt.executeUpdate();
        }
    }

    public void removerPorCpf(String cpf) throws SQLException {
        String sql = "DELETE FROM paciente WHERE cpf = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cpf);
            pstmt.executeUpdate();
        }
    }

    public PacienteEntity buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT id, nome, cpf, data_nascimento, estado, cidade, data_cadastro " +
                     "FROM paciente WHERE cpf = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new PacienteEntity(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    LocalDate.parse(rs.getString("data_nascimento")),
                    rs.getString("estado"),
                    rs.getString("cidade"),
                    LocalDate.parse(rs.getString("data_cadastro"))
                );
            }
            return null;
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM paciente";
        
        try (Connection conn = connect();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getInt("total");
            }
            return 0;
        } catch(SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    public List<PacienteEntity> listarComFiltros(String nome, String cpf, Integer minIdade, Integer maxIdade,   
                                                Integer ano, Integer mes, String status) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT p.* FROM paciente p WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (nome != null && !nome.isEmpty()) {
            sql.append(" AND p.nome LIKE ?");
            params.add("%" + nome + "%");
        }

        if (cpf != null && !cpf.isEmpty()) {
            String cpfNumerico = CPFUtils.getPlainText(cpf);
            sql.append(" AND p.cpf LIKE ?");
            params.add("%" + cpfNumerico + "%");
        }

        if (minIdade != null) {
            sql.append(" AND (strftime('%Y', 'now') - strftime('%Y', p.data_nascimento)) >= ?");
            params.add(minIdade);
        }

        if (maxIdade != null) {
            sql.append(" AND (strftime('%Y', 'now') - strftime('%Y', p.data_nascimento)) <= ?");
            params.add(maxIdade);
        }

        if (ano != null) {
            sql.append(" AND strftime('%Y', p.data_cadastro) = ?");
            params.add(String.valueOf(ano));
        }

        if (mes != null) {
            sql.append(" AND strftime('%m', p.data_cadastro) = ?");
            params.add(String.format("%02d", mes)); 
        }

        if (status != null && !status.isEmpty()) {
            switch (status) {
                case "Testado positivo":
                    sql.append(" AND EXISTS (SELECT 1 FROM teste t WHERE t.paciente_id = p.id AND t.resultado = 1)");
                    break;
                case "Testado negativo":
                    sql.append(" AND EXISTS (SELECT 1 FROM teste t WHERE t.paciente_id = p.id AND t.resultado = 0)");
                    break;
                case "Obito":
                    sql.append(" AND EXISTS (SELECT 1 FROM obito o WHERE o.paciente_id = p.id)");
                    break;
                case "Nao testado": {
                    sql.append(" AND NOT EXISTS (SELECT 1 FROM teste t WHERE t.paciente_id = p.id)");
                    sql.append(" AND NOT EXISTS (SELECT 1 FROM obito o WHERE o.paciente_id = p.id)");
                    break; }
            }
        }

        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = stmt.executeQuery();
            List<PacienteEntity> pacientes = new ArrayList<>();
            
            while (rs.next()) {
                pacientes.add(new PacienteEntity(
                    rs.getInt("id"),
                    rs.getString("nome"),
                    rs.getString("cpf"),
                    LocalDate.parse(rs.getString("data_nascimento")),
                    rs.getString("estado"),
                    rs.getString("cidade"),
                    LocalDate.parse(rs.getString("data_cadastro"))
                ));
            }
            return pacientes;
        }
    }

    public int inserirEmLote(List<PacienteEntity> pacientes) throws SQLException {
        String sql = "INSERT INTO paciente (nome, cpf, data_nascimento, estado, cidade, data_cadastro) VALUES (?, ?, ?, ?, ?, ?)";        Connection conn = null;
        
        try {
            conn = connect();
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            int count = 0;
            for (PacienteEntity paciente : pacientes) {
                stmt.setString(1, paciente.getNome());
                stmt.setString(2, paciente.getCpf());
                stmt.setString(3, paciente.getDataNascimento().toString());
                stmt.setString(4, paciente.getEstado());
                stmt.setString(5, paciente.getCidade());
                stmt.setString(6, paciente.getDataCadastro().toString());
                stmt.addBatch();
                count++;
                
                if (count % 100 == 0) {
                    stmt.executeBatch();
                }
            }
            stmt.executeBatch();
            conn.commit();
            return count;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("Erro ao fechar conexão: " + e.getMessage());
                }
            }
        }
    }

    public void zerar() throws SQLException {
        try (Connection conn = connect();
            Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF");
        }
        
        String sql = "DELETE FROM paciente";
        
        try (Connection conn = connect();
            Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
        
        try (Connection conn = connect();
            Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }
}