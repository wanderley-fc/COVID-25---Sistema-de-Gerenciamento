package Repositories;

import Entities.TesteEntity;
import java.sql.*;
import Entities.*;
import java.time.LocalDate;
import java.util.List;


public class TesteRepository extends SQLiteBaseRepository {
    public void inserir(TesteEntity teste) throws SQLException {
        String sql = "INSERT INTO teste (data_teste, resultado, paciente_id) VALUES (?, ?, ?)";
        
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, teste.getDataTeste().toString());
            stmt.setBoolean(2, teste.getResultado());
            stmt.setInt(3, teste.getPacienteId()); 
            
            stmt.executeUpdate();
        }
    }

    public void atualizar(TesteEntity teste) throws SQLException {
        String sql = "UPDATE teste SET data_teste = ?, resultado = ? WHERE id = ?";
        
        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, teste.getDataTeste().toString());
            stmt.setBoolean(2, teste.getResultado());
            stmt.setInt(3, teste.getId());
            
            stmt.executeUpdate();
        }
    }

    public TesteEntity buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM teste WHERE id = ?";
        
        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new TesteEntity(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("data_teste")),
                    rs.getBoolean("resultado"),
                    rs.getInt("paciente_id")
                );
            }
            return null;
        }
    }

    public TesteEntity buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT t.id, t.data_teste, t.resultado, t.paciente_id " +
                 "FROM teste t " +
                 "JOIN paciente p ON t.paciente_id = p.id " +
                 "WHERE p.cpf = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new TesteEntity(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("data_teste")),
                    rs.getBoolean("resultado"),
                    rs.getInt("paciente_id")
                );
            }
            return null;
        }
    }

    public void removerPorCpf(String cpf) throws SQLException {
        // Busca o ID do paciente pelo CPF
        String sqlPaciente = "SELECT id FROM paciente WHERE cpf = ?";
        int pacienteId;
        
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sqlPaciente)) {
            
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            
            if (!rs.next()) {
                throw new SQLException("Paciente não encontrado para o CPF: " + cpf);
            }
            pacienteId = rs.getInt("id");
        }
        
        String sqlDelete = "DELETE FROM teste WHERE paciente_id = ?";
        
        try (Connection conn = connect();
            PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
            
            pstmt.setInt(1, pacienteId);
            pstmt.executeUpdate();
        }
    }

    public TesteEntity buscarUltimoPorPacienteId(int pacienteId) throws SQLException {
        String sql = "SELECT * FROM teste WHERE paciente_id = ? ORDER BY data_teste DESC LIMIT 1";
        
        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, pacienteId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new TesteEntity(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("data_teste")),
                    rs.getBoolean("resultado"),
                    rs.getInt("paciente_id")
                );
            }
            return null;
        }
    }

    public int countPositivos() {
        String sql = "SELECT COUNT(*) AS total FROM teste WHERE resultado = 1";
        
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

    public int countNegativos() {
        String sql = "SELECT COUNT(*) AS total FROM teste WHERE resultado = 0";
        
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

    public int atualizarEmLote(List<TesteEntity> testes) throws SQLException {
        String sql = "UPDATE teste SET data_teste = ?, resultado = ? WHERE id = ?";
        Connection conn = null;

        try {
            conn = connect();
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(sql);

            int count = 0;
            for (TesteEntity teste : testes) {
                stmt.setString(1, teste.getDataTeste().toString());
                stmt.setBoolean(2, teste.getResultado());
                stmt.setInt(3, teste.getId());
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


    public int inserirEmLote(List<TesteEntity> testes) throws SQLException {
        String sql = "INSERT INTO teste (data_teste, resultado, paciente_id) VALUES (?, ?, ?)"; 
        Connection conn = null;
        
        try {
            conn = connect();
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            int count = 0;
            for (TesteEntity teste : testes) {
                stmt.setString(1, teste.getDataTeste().toString());
                stmt.setBoolean(2, teste.getResultado());
                stmt.setInt(3, teste.getPacienteId());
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
        String sql = "DELETE FROM teste";
        
        try (Connection conn = connect();
            Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
}