package Repositories;

import Entities.ObitoEntity;
import java.sql.*;
import java.time.LocalDate;
import java.util.List;

public class ObitoRepository extends SQLiteBaseRepository {
    public void inserir(ObitoEntity obito) throws SQLException {
        String sql = "INSERT INTO obito (data_obito, paciente_id) VALUES (?, ?)";
        
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, obito.getDataObito().toString()); 
            stmt.setInt(2, obito.getPacienteId());
            
            stmt.executeUpdate();
        }
    }

    public ObitoEntity buscarPorCpf(String cpf) throws SQLException {
        String sql = "SELECT o.id, o.data_obito, o.paciente_id " +
                     "FROM obito o " +
                     "JOIN paciente p ON o.paciente_id = p.id " +
                     "WHERE p.cpf = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, cpf);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new ObitoEntity(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("data_obito")),
                    rs.getInt("paciente_id")
                );
            }
            return null;
        }
    }
    
    public void removerPorCpf(String cpf) throws SQLException {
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
        
        String sqlDelete = "DELETE FROM obito WHERE paciente_id = ?";
        
        try (Connection conn = connect();
             PreparedStatement pstmt = conn.prepareStatement(sqlDelete)) {
            
            pstmt.setInt(1, pacienteId);
            int linhasAfetadas = pstmt.executeUpdate();
        }
    }
    
    public ObitoEntity buscarPorPacienteId(int pacienteId) throws SQLException {
        String sql = "SELECT * FROM obito WHERE paciente_id = ?";
        
        try (Connection conn = connect();
            PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, pacienteId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new ObitoEntity(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("data_obito")),
                    rs.getInt("paciente_id")
                );
            }
            return null;
        }
    }

    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM obito";
        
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

    public int inserirEmLote(List<ObitoEntity> obitos) throws SQLException {
        String sql = "INSERT INTO obito (data_obito, paciente_id) VALUES (?, ?)";
        Connection conn = null;
        
        try {
            conn = connect();
            conn.setAutoCommit(false);
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            int count = 0;
            for (ObitoEntity obito : obitos) {
                stmt.setString(1, obito.getDataObito().toString());
                stmt.setInt(2, obito.getPacienteId());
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
        String sql = "DELETE FROM obito";
        
        try (Connection conn = connect();
            Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }
}