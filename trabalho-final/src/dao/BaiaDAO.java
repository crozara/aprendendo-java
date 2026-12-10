package dao;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dao.exception.AcessoBancoException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import modelo.Baia;
import modelo.SituacaoCadastro;
import modelo.TipoBaia;

public class BaiaDAO {
    private final Connection conexao;

    public BaiaDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public Long cadastrar(Baia baia){
        String sql = "INSERT INTO baia(identificacao, tipo, ocupada, situacao) VALUES(?,?,?,?)";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, baia.getIdentificacao());
            pstmt.setString(2, baia.getTipo().name());
            pstmt.setBoolean(3, baia.isOcupada());
            pstmt.setString(4, baia.getSituacao().name());

            if(pstmt.executeUpdate() == 1){
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if(rs.next()){
                        return rs.getLong(1);
                    } else{
                        throw new AcessoBancoException("Não foi possivel encontrar o código gerado!");
                    }
                } 
            } else {
                throw new AcessoBancoException("Não foi possível cadastrar a baia!");
            }

        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao cadastrar baia!", e);
        }
    }

   public void alterar(Baia baia){
        String sql = "UPDATE baia SET identificacao = ?, tipo = ? WHERE codigo = ? AND situacao = 'ATIVO'";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, baia.getIdentificacao());
            pstmt.setString(2, baia.getTipo().name());
            pstmt.setLong(3, baia.getCodigo());

            if(pstmt.executeUpdate() != 1){
                throw new AcessoBancoException("Não foi possivel fazer a alteração!");
            }
            
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao alterar baia!", e);
        }
   }

    public void inativar(Baia baia){
        if(baia.getSituacao() == SituacaoCadastro.INATIVO){
            throw new AcessoBancoException("Essa baia já está inativa!");
        }

        if(baia.isOcupada() == true){
            throw new AcessoBancoException("Não é permitido inativar uma baia que esteja ocupada!");
        }

        String sql = "UPDATE baia SET situacao = 'INATIVO' WHERE codigo = ? AND situacao = 'ATIVO' AND ocupada = FALSE";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, baia.getCodigo());
            
            if(pstmt.executeUpdate() != 1){
                throw new AcessoBancoException("Não foi possível inativar a baia!");
            }

            baia.inativar();

        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao inativar a baia!", e);
        }
    }

    public Baia buscarPorCodigo(Long codigo){
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE codigo = ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, codigo);
            
            try(ResultSet rs = pstmt.executeQuery()){
                if(rs.next()){
                    return new Baia(
                        codigo, 
                        rs.getString("identificacao"), 
                        TipoBaia.valueOf(rs.getString("tipo")), 
                        rs.getBoolean("ocupada"), 
                        SituacaoCadastro.valueOf(rs.getString("situacao")));
                } 
            }

        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar por codigo!", e);
        }
        return null;
    }

    public List<Baia> buscarPorIdentificacao(String identificacao){
        List<Baia> baias = new ArrayList<Baia>();
        String sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE identificacao ILIKE ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, "%" + identificacao + "%");
            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    baias.add(new Baia(
                        rs.getLong("codigo"), 
                        rs.getString("identificacao"), 
                        TipoBaia.valueOf(rs.getString("tipo")), 
                        rs.getBoolean("ocupada"), 
                        SituacaoCadastro.valueOf(rs.getString("situacao"))));
                }
                return baias;
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar por identificacao!", e);
        }
    }

    public List<Baia> listarBaiaLivres(TipoBaia tipo){
        List<Baia> baias = new ArrayList<Baia>();
        String sql = "";
        if(tipo != null){
            sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE tipo = ? AND ocupada = FALSE AND situacao = 'ATIVO'";
        } else{
            sql = "SELECT codigo, identificacao, tipo, ocupada, situacao FROM baia WHERE ocupada = 'FALSE' AND situacao = 'ATIVO'";
        }

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            if(tipo != null){
                pstmt.setString(1, tipo.name());
            }

            try(ResultSet rs = pstmt.executeQuery()){
                while(rs.next()){
                    baias.add(new Baia(
                        rs.getLong("codigo"), 
                        rs.getString("identificacao"), 
                        TipoBaia.valueOf(rs.getString("tipo")), 
                        rs.getBoolean("ocupada"), 
                        SituacaoCadastro.valueOf(rs.getString("situacao"))));
                }
                return baias;
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao pesquisar por baias livres!", e);
        }
    }

    public void atualizarOcupacao(Long codigo, boolean ocupada){
        String sql = "UPDATE baia SET ocupada = ? WHERE codigo = ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setBoolean(1, ocupada);
            pstmt.setLong(2, codigo);

            if(pstmt.executeUpdate() != 1){
                throw new AcessoBancoException("Não foi possivel atualizar a ocupação!");
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao atualizar ocupação da baia!", e);
        }
    }
}
