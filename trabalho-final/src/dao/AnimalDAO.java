package dao;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.exception.AcessoBancoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Animal;
import modelo.EspeciePorte;
import modelo.SituacaoCadastro;

public class AnimalDAO {
    private final Connection conexao;

    public AnimalDAO(Connection conexao){
        this.conexao = conexao;
    }

    public Long cadastrar(Animal animal){
        String sql = "INSERT INTO animal(nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) VALUES(?,?,?,?,?,?)";
        
        try(PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, animal.getNome());
            pstmt.setString(2, animal.getNomeTutor());
            pstmt.setString(3, animal.getCpfTutor());
            pstmt.setString(4, animal.getContatoTutor());
            pstmt.setString(5, animal.getEspeciePorte().name());
            pstmt.setString(6, animal.getSituacao().name());

            if(pstmt.executeUpdate() == 1){
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if(rs.next()){
                        return rs.getLong(1);
                    }else{
                        throw new AcessoBancoException("Não foi possivel encontrar o código gerado!");
                    }
                }
            }else {
                throw new AcessoBancoException("Não foi possível cadastrar o animal!");
            }

        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao fazer o cadastro do animal!", e);
        }
    }

    public void alterar(Animal animal){
        String sql = "UPDATE animal SET nome = ?, nome_tutor = ?, cpf_tutor = ?, contato_tutor = ?, especie_porte = ? WHERE codigo = ? AND situacao = 'ATIVO'";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, animal.getNome());
            pstmt.setString(2, animal.getNomeTutor());
            pstmt.setString(3, animal.getCpfTutor());
            pstmt.setString(4, animal.getContatoTutor());
            pstmt.setString(5, animal.getEspeciePorte().name());
            pstmt.setLong(6, animal.getCodigo());

            if(pstmt.executeUpdate() != 1){
                throw new AcessoBancoException("Não foi possível fazer a alteração!");
            }

        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao alterar dados!", e);
        }
    }

    public void inativar(Animal animal){
        String sql = "UPDATE animal SET situacao = 'INATIVO' WHERE codigo = ? AND situacao = 'ATIVO'";

        if(animal.getSituacao().name().equals("INATIVO")){
            throw new  AcessoBancoException("Este animal já está inativo!");
        }

        String sql2 = "SELECT 1 FROM internacao WHERE cod_animal =  ? AND status = 'ATIVA'";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql2)) {
            pstmt.setLong(1, animal.getCodigo());

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()){
                    throw new AcessoBancoException("Não é permitido inativar um animal que possua uma internação ativa!");
                }
            } 
        } catch (SQLException e) {
            throw new AcessoBancoException("Falha ao verificar status de internação!", e);
        }       

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, animal.getCodigo());

            if(pstmt.executeUpdate() != 1){
                throw new AcessoBancoException("Não foi possível inativar o animal!");
            }
            animal.inativar();

        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao inativar animal.", e);
        }
    }

    public Animal buscarPorCodigo(Long codigo){
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE codigo = ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, codigo);

            try (ResultSet rs = pstmt.executeQuery()) {
                if(rs.next()){
                    return new Animal(
                        rs.getLong("codigo"),
                        rs.getString("nome"),
                        rs.getString("nome_tutor"),
                        rs.getString("cpf_tutor"),
                        EspeciePorte.valueOf(rs.getString("especie_porte")),
                        rs.getString("contato_tutor"),
                        SituacaoCadastro.valueOf(rs.getString("situacao"))
                    );
                } 
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Não foi possível completar a busca por código!", e);
        }
        return null;
    }

    public List<Animal> buscarPorNome(String nome){
        List<Animal> buscas = new ArrayList<Animal>();
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE nome ILIKE ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, "%" + nome + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while(rs.next()){
                   buscas.add(new Animal(
                        rs.getLong("codigo"), 
                        rs.getString("nome"), 
                        rs.getString("nome_tutor"), 
                        rs.getString("cpf_tutor"),
                        EspeciePorte.valueOf(rs.getString("especie_porte")),
                        rs.getString("contato_tutor"), 
                        SituacaoCadastro.valueOf(rs.getString("situacao")))); 
                }
            } 
            return buscas;
        } catch (SQLException e) {
            throw new AcessoBancoException("Não foi possível completar a busca por nome!", e);
        }
    }

    public List<Animal> buscarPorNomeOuCpf(String algo){
        List<Animal> buscas = new ArrayList<Animal>();
        String sql = "SELECT codigo, nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao FROM animal WHERE nome_tutor ILIKE ? OR cpf_tutor ILIKE ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql) ) {
            pstmt.setString(1, "%" + algo + "%");
            pstmt.setString(2, "%" + algo + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    buscas.add(new Animal(
                        rs.getLong("codigo"), 
                        rs.getString("nome"), 
                        rs.getString("nome_tutor"), 
                        rs.getString("cpf_tutor"), 
                        EspeciePorte.valueOf(rs.getString("especie_porte")), 
                        rs.getString("contato_tutor"), 
                        SituacaoCadastro.valueOf(rs.getString("situacao"))));

                }
            }

            return buscas;
        } catch (SQLException e) {
            throw new AcessoBancoException("Não foi possivel completar a busca pelos dados do tutor!", e);
        }
    }
}
