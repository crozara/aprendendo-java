package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import dao.exception.AcessoBancoException;
import modelo.Animal;
import modelo.Baia;
import modelo.Internacao;
import modelo.ProcedimentoRealizado;
import modelo.SituacaoCadastro;
import modelo.StatusInternacao;
import modelo.TipoProcedimento;

public class InternacaoDAO {
    private final Connection conexao;

    public InternacaoDAO(Connection conexao) {
        this.conexao = conexao;
    }

    public Long abrirInternacao(Internacao internacao) {
        if (internacao.getAnimal().getSituacao() == SituacaoCadastro.INATIVO) {
            throw new AcessoBancoException("Não é possível abrir internação de um animal INATIVO.");
        }

        if (internacao.getBaia().getSituacao() == SituacaoCadastro.INATIVO) {
            throw new AcessoBancoException("Não é possível abrir internação em uma baia INATIVA.");
        }

        if (internacao.getBaia().isOcupada()) {
            throw new AcessoBancoException("Não é possível abrir internação em uma baia OCUPADA.");
        }

        String sqlVerifica = "SELECT 1 FROM internacao WHERE cod_animal = ? AND status = 'ATIVA' LIMIT 1";
        String sql = "INSERT INTO internacao(cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, status, valor_total_faturado) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try {
            try (PreparedStatement pstmt = conexao.prepareStatement(sqlVerifica)) {
                pstmt.setLong(1, internacao.getAnimal().getCodigo());
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        throw new AcessoBancoException("Este animal já possui uma internação ATIVA.");
                    }
                }
            }

            try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setLong(1, internacao.getAnimal().getCodigo());
                pstmt.setLong(2, internacao.getBaia().getCodigo());
                pstmt.setString(3, internacao.getVeterinarioResponsavel());
                pstmt.setDate(4, Date.valueOf(internacao.getDataEntrada()));
                pstmt.setTime(5, Time.valueOf(internacao.getHoraEntrada()));
                pstmt.setString(6, internacao.getStatus().name());
                pstmt.setDouble(7, internacao.getValorTotalFaturado());

                if (pstmt.executeUpdate() == 1) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            return rs.getLong(1);
                        } else {
                            throw new AcessoBancoException("Não foi possível encontrar o código gerado!");
                        }
                    }
                } else {
                    throw new AcessoBancoException("Não foi possível abrir a internação!");
                }
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao abrir internação!", e);
        }
    }

    public Long registrarProcedimento(Long codInternacao, ProcedimentoRealizado procedimento) {
        String sqlVerifica = "SELECT 1 FROM internacao WHERE codigo = ? AND status = 'ATIVA' LIMIT 1";
        String sql = "INSERT INTO procedimento_realizado(cod_internacao, tipo, descricao, data_hora, valor_base) VALUES (?, ?, ?, ?, ?)";

        try {
            try (PreparedStatement pstmt = conexao.prepareStatement(sqlVerifica)) {
                pstmt.setLong(1, codInternacao);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new AcessoBancoException("Internação não encontrada ou já encerrada!");
                    }
                }
            }

            try (PreparedStatement pstmt = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setLong(1, codInternacao);
                pstmt.setString(2, procedimento.getTipo().name());
                pstmt.setString(3, procedimento.getDescricao());
                pstmt.setTimestamp(4, Timestamp.valueOf(procedimento.getDataHora()));
                pstmt.setDouble(5, procedimento.getValorBase());

                if (pstmt.executeUpdate() == 1) {
                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            return rs.getLong(1);
                        } else {
                            throw new AcessoBancoException("Não foi possível encontrar o código gerado!");
                        }
                    }
                } else {
                    throw new AcessoBancoException("Não foi possível registrar o procedimento!");
                }
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao registrar procedimento!", e);
        }
    }

    public void encerrarInternacao(Internacao internacao) {
        String sql = "UPDATE internacao SET data_saida = ?, hora_saida = ?, status = ?, valor_total_faturado = ? WHERE codigo = ? AND status = 'ATIVA'";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setDate(1, Date.valueOf(internacao.getDataSaida()));
            pstmt.setTime(2, Time.valueOf(internacao.getHoraSaida()));
            pstmt.setString(3, internacao.getStatus().name());
            pstmt.setDouble(4, internacao.getValorTotalFaturado());
            pstmt.setLong(5, internacao.getCodigo());

            if (pstmt.executeUpdate() != 1) {
                throw new AcessoBancoException("Não foi possível encerrar a internação!");
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao encerrar internação!", e);
        }
    }

    public Internacao buscarPorCodigo(Long codigo) {
        String sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE codigo = ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setLong(1, codigo);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return montarInternacao(rs);
                }
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar internação por código!", e);
        }
        return null;
    }

    public List<Internacao> buscarPorAnimalOuTutor(String termo) {
        List<Internacao> internacoes = new ArrayList<Internacao>();
        String sql = "SELECT internacao.codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado " +
                     "FROM internacao INNER JOIN animal ON internacao.cod_animal = animal.codigo " +
                     "WHERE animal.nome ILIKE ? OR animal.nome_tutor ILIKE ? OR animal.cpf_tutor ILIKE ?";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            pstmt.setString(1, "%" + termo + "%");
            pstmt.setString(2, "%" + termo + "%");
            pstmt.setString(3, "%" + termo + "%");

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    internacoes.add(montarInternacao(rs));
                }
                return internacoes;
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar internação por animal ou tutor!", e);
        }
    }

    public List<Internacao> buscarPorPeriodoEntrada(LocalDate dataInicio, LocalDate dataFim) {
        List<Internacao> internacoes = new ArrayList<Internacao>();
        String sql = "";

        if (dataInicio != null && dataFim != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada >= ? AND data_entrada <= ?";
        } else if (dataInicio != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada >= ?";
        } else if (dataFim != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_entrada <= ?";
        } else {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao";
        }

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            if (dataInicio != null && dataFim != null) {
                pstmt.setDate(1, Date.valueOf(dataInicio));
                pstmt.setDate(2, Date.valueOf(dataFim));
            } else if (dataInicio != null) {
                pstmt.setDate(1, Date.valueOf(dataInicio));
            } else if (dataFim != null) {
                pstmt.setDate(1, Date.valueOf(dataFim));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    internacoes.add(montarInternacao(rs));
                }
                return internacoes;
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar internação por período de entrada!", e);
        }
    }

    public List<Internacao> buscarPorPeriodoSaida(LocalDate dataInicio, LocalDate dataFim) {
        List<Internacao> internacoes = new ArrayList<Internacao>();
        String sql = "";

        if (dataInicio != null && dataFim != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida >= ? AND data_saida <= ?";
        } else if (dataInicio != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida >= ?";
        } else if (dataFim != null) {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida <= ?";
        } else {
            sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE data_saida IS NOT NULL";
        }

        try (PreparedStatement pstmt = conexao.prepareStatement(sql)) {
            if (dataInicio != null && dataFim != null) {
                pstmt.setDate(1, Date.valueOf(dataInicio));
                pstmt.setDate(2, Date.valueOf(dataFim));
            } else if (dataInicio != null) {
                pstmt.setDate(1, Date.valueOf(dataInicio));
            } else if (dataFim != null) {
                pstmt.setDate(1, Date.valueOf(dataFim));
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    internacoes.add(montarInternacao(rs));
                }
                return internacoes;
            }
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao buscar internação por período de saída!", e);
        }
    }

    public List<Internacao> listarAtivas() {
        List<Internacao> internacoes = new ArrayList<Internacao>();
        String sql = "SELECT codigo, cod_animal, cod_baia, veterinario_responsavel, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado FROM internacao WHERE status = 'ATIVA' AND data_saida IS NULL";

        try (PreparedStatement pstmt = conexao.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                internacoes.add(montarInternacao(rs));
            }
            return internacoes;
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao listar internações ativas!", e);
        }
    }

    private Internacao montarInternacao(ResultSet rs) {
        try {
            AnimalDAO animalDAO = new AnimalDAO(conexao);
            BaiaDAO baiaDAO = new BaiaDAO(conexao);

            Animal animal = animalDAO.buscarPorCodigo(rs.getLong("cod_animal"));
            Baia baia = baiaDAO.buscarPorCodigo(rs.getLong("cod_baia"));

            LocalDate dataSaida = null;
            if (rs.getDate("data_saida") != null) {
                dataSaida = rs.getDate("data_saida").toLocalDate();
            }

            LocalTime horaSaida = null;
            if (rs.getTime("hora_saida") != null) {
                horaSaida = rs.getTime("hora_saida").toLocalTime();
            }

            Internacao internacao = new Internacao(
                rs.getLong("codigo"),
                animal,
                baia,
                rs.getString("veterinario_responsavel"),
                rs.getDate("data_entrada").toLocalDate(),
                rs.getTime("hora_entrada").toLocalTime(),
                dataSaida,
                horaSaida,
                StatusInternacao.valueOf(rs.getString("status")),
                rs.getDouble("valor_total_faturado")
            );

            String sqlProc = "SELECT codigo, tipo, descricao, data_hora, valor_base FROM procedimento_realizado WHERE cod_internacao = ?";
            try (PreparedStatement pstmt = conexao.prepareStatement(sqlProc)) {
                pstmt.setLong(1, internacao.getCodigo());
                try (ResultSet rsProc = pstmt.executeQuery()) {
                    double fatorAnimal = animal.getEspeciePorte().getFatorComplexidade();
                    while (rsProc.next()) {
                        internacao.adicionarProcedimento(new ProcedimentoRealizado(
                            rsProc.getLong("codigo"),
                            rsProc.getDouble("valor_base"),
                            fatorAnimal,
                            TipoProcedimento.valueOf(rsProc.getString("tipo")),
                            rsProc.getString("descricao"),
                            rsProc.getTimestamp("data_hora").toLocalDateTime()
                        ));
                    }
                }
            }

            return internacao;
        } catch (SQLException e) {
            throw new AcessoBancoException("Erro ao montar dados da internação!", e);
        }
    }
}