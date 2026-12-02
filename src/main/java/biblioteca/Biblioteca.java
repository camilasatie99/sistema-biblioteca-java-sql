package biblioteca;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Regras de empréstimo, devolução e multas, sem banco de dados: fácil de testar. */
public class Biblioteca {
    private final Map<String, Item> acervo = new LinkedHashMap<>();
    private final List<Emprestimo> historico = new ArrayList<>();
    private final Map<Integer, BigDecimal> multasPendentes = new HashMap<>();

    public void cadastrar(Item item) {
        if (acervo.putIfAbsent(item.codigo(), item) != null) {
            throw new IllegalArgumentException("Já existe um item com o código " + item.codigo() + ".");
        }
    }

    public Emprestimo emprestar(String codigo, Usuario usuario, LocalDate data) {
        Item item = buscar(codigo);
        if (emprestimoAberto(codigo) != null) {
            throw new OperacaoRecusadaException(MotivoRecusa.ITEM_EMPRESTADO);
        }
        if (multaPendente(usuario).signum() > 0) {
            throw new OperacaoRecusadaException(MotivoRecusa.MULTA_PENDENTE);
        }
        if (emprestimosAbertos(usuario).size() >= usuario.tipo().limiteItens()) {
            throw new OperacaoRecusadaException(MotivoRecusa.LIMITE_ATINGIDO);
        }
        Emprestimo emprestimo = new Emprestimo(item, usuario, data);
        historico.add(emprestimo);
        return emprestimo;
    }

    /** Registra a devolução e devolve a multa gerada (zero se estiver no prazo). */
    public BigDecimal devolver(String codigo, LocalDate data) {
        buscar(codigo);
        Emprestimo emprestimo = emprestimoAberto(codigo);
        if (emprestimo == null) {
            throw new OperacaoRecusadaException(MotivoRecusa.ITEM_NAO_EMPRESTADO);
        }
        emprestimo.registrarDevolucao(data);
        BigDecimal multa = emprestimo.multa(data);
        if (multa.signum() > 0) {
            multasPendentes.merge(emprestimo.usuario().id(), multa, BigDecimal::add);
        }
        return multa;
    }

    public void pagarMultas(Usuario usuario) {
        multasPendentes.remove(usuario.id());
    }

    public BigDecimal multaPendente(Usuario usuario) {
        return multasPendentes.getOrDefault(usuario.id(), BigDecimal.ZERO);
    }

    public boolean disponivel(String codigo) {
        buscar(codigo);
        return emprestimoAberto(codigo) == null;
    }

    public List<Emprestimo> emprestimosAbertos(Usuario usuario) {
        return historico.stream().filter(Emprestimo::emAberto).filter(e -> e.usuario().id() == usuario.id()).toList();
    }

    /** Empréstimos em aberto e vencidos, do mais atrasado para o menos atrasado. */
    public List<Emprestimo> atrasados(LocalDate hoje) {
        return historico.stream()
                .filter(Emprestimo::emAberto)
                .filter(e -> e.diasDeAtraso(hoje) > 0)
                .sorted(Comparator.comparingLong((Emprestimo e) -> e.diasDeAtraso(hoje)).reversed())
                .toList();
    }

    /** Os itens mais emprestados, com a quantidade de empréstimos de cada um. */
    public List<Map.Entry<Item, Long>> maisEmprestados(int quantos) {
        return historico.stream()
                .collect(Collectors.groupingBy(Emprestimo::item, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.<Item, Long>comparingByValue().reversed())
                .limit(quantos)
                .toList();
    }

    public Map<TipoUsuario, Long> emprestimosPorTipoDeUsuario() {
        return historico.stream().collect(Collectors.groupingBy(
                e -> e.usuario().tipo(), () -> new EnumMap<>(TipoUsuario.class), Collectors.counting()));
    }

    /** Itens que nunca saíram da biblioteca: candidatos a divulgação. */
    public List<Item> nuncaEmprestados() {
        var emprestados = historico.stream().map(e -> e.item().codigo()).collect(Collectors.toSet());
        return acervo.values().stream().filter(i -> !emprestados.contains(i.codigo())).toList();
    }

    public Map<String, Item> acervo() {
        return Map.copyOf(acervo);
    }

    private Item buscar(String codigo) {
        Item item = acervo.get(codigo);
        if (item == null) {
            throw new OperacaoRecusadaException(MotivoRecusa.ITEM_INEXISTENTE);
        }
        return item;
    }

    private Emprestimo emprestimoAberto(String codigo) {
        return historico.stream().filter(Emprestimo::emAberto)
                .filter(e -> e.item().codigo().equals(codigo)).findFirst().orElse(null);
    }

}
