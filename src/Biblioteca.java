public class Biblioteca {
    private ItemBiblioteca[] acervo;
    private int totalItens;

    public Biblioteca(int capacidade) {
        acervo = new ItemBiblioteca[capacidade];
        totalItens = 0;
    }

    public void cadastrarItem(ItemBiblioteca item) {
        if (totalItens < acervo.length) {
            acervo[totalItens] = item;
            totalItens++;
        } else {
            System.out.println("Sem espaço para novos itens.");
        }
    }

    public void emprestar(ItemBiblioteca item, Usuario usuario) {
        if (!item.isDisponivel()) {
            System.out.println("Item já emprestado: " + item.getTitulo());
            return;
        }
        if (usuario.getQuantidadeEmprestada() >= usuario.getLimiteItens()) {
            System.out.println("Empréstimo recusado. Limite atingido para: " + usuario.getNome());
            return;
        }
        
        item.mudarDisponibilidade(false);
        usuario.adicionarEmprestimo();
        System.out.println("Empréstimo realizado: " + item.getTitulo() + " para " + usuario.getNome());
    }

    public void devolver(ItemBiblioteca item, Usuario usuario) {
        if (item.isDisponivel()) {
            System.out.println("Item já está disponível na biblioteca.");
            return;
        }
        
        item.mudarDisponibilidade(true);
        usuario.removerEmprestimo();
        System.out.println("Devolução realizada: " + item.getTitulo() + " por " + usuario.getNome());
    }

    public void listarAcervo() {
        System.out.println("\n--- Acervo ---");
        for (int i = 0; i < totalItens; i++) {
            ItemBiblioteca item = acervo[i];
            String status = item.isDisponivel() ? "Disponível" : "Emprestado";
            System.out.println(item.getCodigo() + " | " + item.getTitulo() + " (" + status + ") - Prazo: " 
                + item.getPrazoDias() + " dias, Multa: R$" + item.getValorMultaDiaria() + "/dia");
        }
        System.out.println("--------------\n");
    }
}