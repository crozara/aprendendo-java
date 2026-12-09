package principal;

import dao.DAOFactory;

public class App {
    public static void main(String[] args) {
        try( DAOFactory daoFactory = new DAOFactory()){
            daoFactory.abrirConexao();
            System.out.println("Conectado ao banco vetcare com sucesso!");
        } catch (Exception e) {
         //   new DAOFactory().mostrarErro("Falha no teste de conexão", e);
        }
    }
}
