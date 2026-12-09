package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import dao.exception.AcessoBancoException;

public class ConexaoFactory {
    private static final String url = "jdbc:postgresql://localhost:5432/vetcare";
    private static final String user = "postgres";
    private static final String senha = "12345";

    //Precisa para não instanciar, por isso do private.
    private ConexaoFactory() {}
    
    public static Connection getConexao(){
        try {
            return DriverManager.getConnection(url, user, senha);
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao conectar no banco de dados", e);
        }
    }
}
