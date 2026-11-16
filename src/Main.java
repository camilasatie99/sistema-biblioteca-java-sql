public class Main {
    public static void main(String[] args) {
        Biblioteca bib = new Biblioteca(10);
        
        Livro l1 = new Livro("L01", "Estruturas de Dados");
        Livro l2 = new Livro("L02", "Clean Code");
        Revista r1 = new Revista("R01", "Tech Monthly");
        Revista r2 = new Revista("R02", "Design Patterns");
        
        bib.cadastrarItem(l1);
        bib.cadastrarItem(l2);
        bib.cadastrarItem(r1);
        bib.cadastrarItem(r2);
        
        Aluno aluno = new Aluno("João");
        
        bib.emprestar(l1, aluno);
        bib.emprestar(l2, aluno);
        bib.emprestar(r1, aluno);
        
        bib.emprestar(r2, aluno);
        
        bib.listarAcervo();
    }
}
