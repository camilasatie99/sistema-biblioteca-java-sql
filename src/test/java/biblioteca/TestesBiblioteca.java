package biblioteca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Testes das regras da biblioteca, sem dependências externas: rodam só com o JDK.
 * Uso: ./testes.sh (ou veja o passo a passo no README).
 */
public class TestesBiblioteca {
    private static final LocalDate DIA = LocalDate.of(2026, 11, 2);
    private static final Usuario ALUNO = new Usuario(1, "João", TipoUsuario.ALUNO);
    private static final Usuario PROFESSORA = new Usuario(2, "Mariana", TipoUsuario.PROFESSOR);

    public static void main(String[] args) {
        Map<String, Runnable> testes = new LinkedHashMap<>();
        testes.put("prazo e multa dependem do tipo de item", TestesBiblioteca::prazoEMultaPorTipo);
        testes.put("empréstimo deixa o item indisponível", TestesBiblioteca::emprestimoIndisponibiliza);
        testes.put("item emprestado não pode sair de novo", TestesBiblioteca::itemJaEmprestado);
        testes.put("aluno tem limite de 3 itens", TestesBiblioteca::limiteDoAluno);
        testes.put("professora tem limite de 5 itens", TestesBiblioteca::limiteDaProfessora);
        testes.put("devolução no prazo não gera multa", TestesBiblioteca::devolucaoNoPrazo);
        testes.put("atraso gera multa por dia", TestesBiblioteca::multaPorAtraso);
        testes.put("multa pendente bloqueia novo empréstimo até o pagamento", TestesBiblioteca::multaBloqueia);
        testes.put("devolução antes da retirada é recusada", TestesBiblioteca::devolucaoAntesDaRetirada);
        testes.put("item inexistente é recusado", TestesBiblioteca::itemInexistente);
        testes.put("código duplicado não entra no acervo", TestesBiblioteca::codigoDuplicado);
        testes.put("atrasados vêm do mais atrasado para o menos", TestesBiblioteca::ordemDosAtrasados);
        testes.put("relatórios: mais emprestados, por tipo e nunca emprestados", TestesBiblioteca::relatorios);
        testes.put("campos obrigatórios são validados", TestesBiblioteca::validacao);

        List<String> falhas = new ArrayList<>();
        testes.forEach((nome, teste) -> {
            try {
                teste.run();
                System.out.println("  ok    " + nome);
            } catch (Throwable erro) {
                falhas.add(nome);
                System.out.println("  FALHOU " + nome + " -> " + erro.getMessage());
            }
        });
        System.out.printf("%n%d testes, %d falhas%n", testes.size(), falhas.size());
        if (!falhas.isEmpty()) System.exit(1);
    }

    private static Biblioteca biblioteca() {
        var bib = new Biblioteca();
        for (int i = 1; i <= 6; i++) bib.cadastrar(new Livro("L0" + i, "Livro " + i, "Autor " + i, "Computação"));
        bib.cadastrar(new Revista("R01", "Tech Monthly", "nº 42"));
        return bib;
    }

    static void prazoEMultaPorTipo() {
        var bib = biblioteca();
        igual(DIA.plusDays(14), bib.emprestar("L01", ALUNO, DIA).devolucaoPrevista(), "prazo do livro");
        igual(DIA.plusDays(7), bib.emprestar("R01", ALUNO, DIA).devolucaoPrevista(), "prazo da revista");
    }

    static void emprestimoIndisponibiliza() {
        var bib = biblioteca();
        verdade(bib.disponivel("L01"), "antes");
        bib.emprestar("L01", ALUNO, DIA);
        verdade(!bib.disponivel("L01"), "depois");
    }

    static void itemJaEmprestado() {
        var bib = biblioteca();
        bib.emprestar("L01", ALUNO, DIA);
        recusa(MotivoRecusa.ITEM_EMPRESTADO, () -> bib.emprestar("L01", PROFESSORA, DIA));
    }

    static void limiteDoAluno() {
        var bib = biblioteca();
        for (int i = 1; i <= 3; i++) bib.emprestar("L0" + i, ALUNO, DIA);
        recusa(MotivoRecusa.LIMITE_ATINGIDO, () -> bib.emprestar("L04", ALUNO, DIA));
    }

    static void limiteDaProfessora() {
        var bib = biblioteca();
        for (int i = 1; i <= 5; i++) bib.emprestar("L0" + i, PROFESSORA, DIA);
        recusa(MotivoRecusa.LIMITE_ATINGIDO, () -> bib.emprestar("L06", PROFESSORA, DIA));
    }

    static void devolucaoNoPrazo() {
        var bib = biblioteca();
        bib.emprestar("L01", ALUNO, DIA);
        igual(BigDecimal.ZERO, bib.devolver("L01", DIA.plusDays(14)), "multa");
        verdade(bib.disponivel("L01"), "volta a ficar disponível");
    }

    static void multaPorAtraso() {
        var bib = biblioteca();
        bib.emprestar("R01", ALUNO, DIA);
        igual(new BigDecimal("3.00"), bib.devolver("R01", DIA.plusDays(10)), "3 dias x R$ 1,00");
        bib.emprestar("L01", PROFESSORA, DIA);
        igual(new BigDecimal("2.50"), bib.devolver("L01", DIA.plusDays(19)), "5 dias x R$ 0,50");
    }

    static void multaBloqueia() {
        var bib = biblioteca();
        bib.emprestar("R01", ALUNO, DIA);
        bib.devolver("R01", DIA.plusDays(8));
        igual(new BigDecimal("1.00"), bib.multaPendente(ALUNO), "multa pendente");
        recusa(MotivoRecusa.MULTA_PENDENTE, () -> bib.emprestar("L01", ALUNO, DIA.plusDays(8)));
        bib.pagarMultas(ALUNO);
        bib.emprestar("L01", ALUNO, DIA.plusDays(8));
    }

    static void devolucaoAntesDaRetirada() {
        var bib = biblioteca();
        bib.emprestar("L01", ALUNO, DIA);
        recusa(MotivoRecusa.DATA_INVALIDA, () -> bib.devolver("L01", DIA.minusDays(1)));
    }

    static void itemInexistente() {
        var bib = biblioteca();
        recusa(MotivoRecusa.ITEM_INEXISTENTE, () -> bib.emprestar("X99", ALUNO, DIA));
        recusa(MotivoRecusa.ITEM_NAO_EMPRESTADO, () -> bib.devolver("L01", DIA));
    }

    static void codigoDuplicado() {
        var bib = biblioteca();
        lanca(IllegalArgumentException.class, () -> bib.cadastrar(new Livro("L01", "Outro", "Alguém", "Arte")));
    }

    static void ordemDosAtrasados() {
        var bib = biblioteca();
        bib.emprestar("L01", ALUNO, DIA);
        bib.emprestar("R01", PROFESSORA, DIA);
        var atrasados = bib.atrasados(DIA.plusDays(20));
        igual(2, atrasados.size(), "quantidade");
        igual("R01", atrasados.get(0).item().codigo(), "revista atrasa mais (prazo menor)");
        igual(13L, atrasados.get(0).diasDeAtraso(DIA.plusDays(20)), "dias");
    }

    static void relatorios() {
        var bib = biblioteca();
        bib.emprestar("L01", ALUNO, DIA);
        bib.devolver("L01", DIA.plusDays(3));
        bib.emprestar("L01", PROFESSORA, DIA.plusDays(4));
        bib.emprestar("L02", ALUNO, DIA.plusDays(4));
        igual("L01", bib.maisEmprestados(1).get(0).getKey().codigo(), "mais emprestado");
        igual(2L, bib.maisEmprestados(1).get(0).getValue(), "vezes");
        igual(2L, bib.emprestimosPorTipoDeUsuario().get(TipoUsuario.ALUNO), "empréstimos de alunos");
        igual(5, bib.nuncaEmprestados().size(), "nunca emprestados");
    }

    static void validacao() {
        lanca(IllegalArgumentException.class, () -> new Livro(" ", "Título", "Autor", "Arte"));
        lanca(IllegalArgumentException.class, () -> new Usuario(3, "", TipoUsuario.ALUNO));
    }

    // ---- mini asserts ----
    private static void igual(Object esperado, Object obtido, String contexto) {
        boolean ok = esperado instanceof BigDecimal e && obtido instanceof BigDecimal o
                ? e.compareTo(o) == 0 : esperado.equals(obtido);
        if (!ok) throw new AssertionError(contexto + ": esperado " + esperado + ", obtido " + obtido);
    }

    private static void verdade(boolean condicao, String contexto) {
        if (!condicao) throw new AssertionError(contexto);
    }

    private static void recusa(MotivoRecusa motivo, Runnable acao) {
        try {
            acao.run();
        } catch (OperacaoRecusadaException e) {
            igual(motivo, e.motivo(), "motivo da recusa");
            return;
        }
        throw new AssertionError("esperava recusa por " + motivo);
    }

    private static void lanca(Class<? extends Throwable> tipo, Runnable acao) {
        try {
            acao.run();
        } catch (Throwable e) {
            if (tipo.isInstance(e)) return;
            throw new AssertionError("esperava " + tipo.getSimpleName() + ", veio " + e);
        }
        throw new AssertionError("esperava " + tipo.getSimpleName());
    }
}
