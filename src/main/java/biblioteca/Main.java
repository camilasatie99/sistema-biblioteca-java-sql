package biblioteca;

import java.time.LocalDate;

/** Demonstração no terminal: um mês de movimento na biblioteca. */
public class Main {
    public static void main(String[] args) {
        var bib = new Biblioteca();
        bib.cadastrar(new Livro("L01", "Estruturas de Dados", "Jayme Szwarcfiter", "Computação"));
        bib.cadastrar(new Livro("L02", "Clean Code", "Robert C. Martin", "Computação"));
        bib.cadastrar(new Livro("L03", "Dom Casmurro", "Machado de Assis", "Literatura"));
        bib.cadastrar(new Livro("L04", "O Programador Pragmático", "Andrew Hunt", "Computação"));
        bib.cadastrar(new Revista("R01", "Tech Monthly", "nº 42"));

        var joao = new Usuario(1, "João", TipoUsuario.ALUNO);
        var mariana = new Usuario(2, "Mariana", TipoUsuario.PROFESSOR);
        var inicio = LocalDate.of(2026, 11, 2);

        bib.emprestar("L01", joao, inicio);
        bib.emprestar("R01", joao, inicio);
        bib.emprestar("L02", mariana, inicio.plusDays(1));

        System.out.println("Revista devolvida com 3 dias de atraso. Multa: R$ " + bib.devolver("R01", inicio.plusDays(10)));

        try {
            bib.emprestar("L03", joao, inicio.plusDays(11));
        } catch (OperacaoRecusadaException e) {
            System.out.println("Empréstimo recusado para João: " + e.getMessage());
        }
        bib.pagarMultas(joao);
        bib.emprestar("L03", joao, inicio.plusDays(11));
        System.out.println("Depois de pagar a multa, João levou Dom Casmurro.");

        var hoje = inicio.plusDays(20);
        System.out.println("\nAtrasados em " + hoje + ":");
        bib.atrasados(hoje).forEach(e -> System.out.printf("  %s com %s: %d dias, multa até agora R$ %s%n",
                e.item().titulo(), e.usuario().nome(), e.diasDeAtraso(hoje), e.multa(hoje)));

        System.out.println("\nEmpréstimos por tipo de usuário: " + bib.emprestimosPorTipoDeUsuario());
        System.out.println("Nunca emprestados: " + bib.nuncaEmprestados().stream().map(Item::titulo).toList());
    }
}
