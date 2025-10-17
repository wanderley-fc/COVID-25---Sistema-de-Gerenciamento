package Repositories;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public abstract class SQLiteBaseRepository {

    private static final String DB_FILE = "database.db";
    private static final String _STRING_CONEXAO_ = "jdbc:sqlite:" + DB_FILE;

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("Erro ao carregar o driver SQLite: " + e.getMessage());
        }
    }


    public SQLiteBaseRepository() {
        inicializarBancoSeNecessario();
    }

    protected Connection connect() throws SQLException {
        return DriverManager.getConnection(_STRING_CONEXAO_);
    }

    private void inicializarBancoSeNecessario() {
        File dbFile = new File(DB_FILE);
        boolean bancoExiste = dbFile.exists();

        if (!bancoExiste) {
            try (Connection conn = connect();
                 Statement stmt = conn.createStatement()) {

                System.out.println("Criando novo banco de dados e tabelas...");

                String criarTabelaPaciente = "CREATE TABLE IF NOT EXISTS paciente (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "nome TEXT NOT NULL," +
                        "cpf TEXT UNIQUE NOT NULL," +
                        "data_nascimento TEXT NOT NULL," +
                        "estado TEXT NOT NULL," +
                        "cidade TEXT NOT NULL," +
                        "data_cadastro TEXT NOT NULL" +
                        ");";

                String criarTabelaTeste = "CREATE TABLE IF NOT EXISTS teste (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "data_teste TEXT NOT NULL," +
                        "resultado INTEGER NOT NULL," +
                        "paciente_id INTEGER NOT NULL," +
                        "FOREIGN KEY (paciente_id) REFERENCES paciente(id)" +
                        ");";

                String criarTabelaObito = "CREATE TABLE IF NOT EXISTS obito (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "data_obito TEXT NOT NULL," +
                        "paciente_id INTEGER NOT NULL," +
                        "FOREIGN KEY (paciente_id) REFERENCES paciente(id)" +
                        ");";

                stmt.execute(criarTabelaPaciente);
                stmt.execute(criarTabelaTeste);
                stmt.execute(criarTabelaObito);
                
            } catch (SQLException e) {
                System.err.println("Erro ao inicializar o banco de dados: " + e.getMessage());
            }
        }
    }
}
