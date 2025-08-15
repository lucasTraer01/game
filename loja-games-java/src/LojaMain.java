import java.io.*;
import java.util.*;

/**
 * Projeto: Loja de Games (exemplo simples em Java)
 * Recursos implementados:
 * 1) Sistema de avaliação (1 a 5 estrelas).
 * 2) Filtros por categoria e por faixa de preço.
 * 3) Classe Desenvolvedor associada aos games.
 * 4) Sistema de descontos por game.
 * 5) Persistência de dados em arquivo (CSV).
 *
 * Como compilar:
 *   javac src/LojaMain.java
 *
 * Como executar (Linux/Mac):
 *   java -cp src LojaMain
 *
 * Como executar (Windows - CMD/PowerShell):
 *   java -cp src LojaMain
 */
class Desenvolvedor {
    private String nome;
    private String pais;

    public Desenvolvedor(String nome, String pais) {
        this.nome = nome;
        this.pais = pais;
    }

    public String getNome() { return nome; }
    public String getPais() { return pais; }

    @Override
    public String toString() {
        return nome + " (" + pais + ")";
    }
}

class Game {
    private String nome;
    private String categoria;
    private double preco;
    private int avaliacao; // 1..5 (0 = sem avaliação)
    private Desenvolvedor desenvolvedor;

    public Game(String nome, String categoria, double preco, Desenvolvedor dev) {
        this.nome = nome;
        this.categoria = categoria;
        this.preco = preco;
        this.desenvolvedor = dev;
        this.avaliacao = 0;
    }

    public String getNome() { return nome; }
    public String getCategoria() { return categoria; }
    public double getPreco() { return preco; }
    public int getAvaliacao() { return avaliacao; }
    public Desenvolvedor getDesenvolvedor() { return desenvolvedor; }

    /** Avalia com nota inteira de 1 a 5. */
    public void avaliar(int nota) {
        if (nota < 1 || nota > 5) {
            throw new IllegalArgumentException("Avaliação inválida: use 1 a 5");
        }
        this.avaliacao = nota;
    }

    /** Aplica desconto percentual de 0 < p <= 100. */
    public void aplicarDesconto(double percentual) {
        if (percentual <= 0 || percentual > 100) {
            throw new IllegalArgumentException("Percentual inválido: 0 < p <= 100");
        }
        this.preco -= (this.preco * percentual / 100.0);
        // Arredonda para 2 casas (apresentação)
        this.preco = Math.round(this.preco * 100.0) / 100.0;
    }

    @Override
    public String toString() {
        String estrelas = (avaliacao == 0) ? "sem avaliação" : (avaliacao + "★");
        return nome + " | " + categoria + " | R$ " + String.format(Locale.US, "%.2f", preco)
                + " | Avaliação: " + estrelas + " | Dev: " + desenvolvedor;
    }

    /** Serializa para CSV usando ponto e vírgula como separador. */
    public String toCSV() {
        // Garantindo ponto como separador decimal
        String precoStr = String.format(Locale.US, "%.2f", preco);
        return esc(nome) + ";" + esc(categoria) + ";" + precoStr + ";" + avaliacao + ";" +
               esc(desenvolvedor.getNome()) + ";" + esc(desenvolvedor.getPais());
    }

    /** Escapa ; e quebras de linha. */
    private static String esc(String s) {
        if (s == null) return "";
        s = s.replace(";", ","); // evita quebrar o CSV
        s = s.replace("\n", " ").replace("\r", " ");
        return s;
    }

    /** Fábrica a partir de uma linha CSV do formato gerado por toCSV(). */
    public static Game fromCSV(String linha) {
        String[] d = linha.split(";", -1);
        if (d.length < 6) throw new IllegalArgumentException("Linha CSV inválida: " + linha);
        String nome = d[0];
        String categoria = d[1];
        double preco = Double.parseDouble(d[2]);
        int avaliacao = Integer.parseInt(d[3]);
        Desenvolvedor dev = new Desenvolvedor(d[4], d[5]);
        Game g = new Game(nome, categoria, preco, dev);
        if (avaliacao >= 1 && avaliacao <= 5) g.avaliar(avaliacao);
        return g;
    }
}

class LojaDeGames {
    private final List<Game> games = new ArrayList<>();

    public void adicionarGame(Game game) { games.add(game); }

    public void listarTodos() {
        if (games.isEmpty()) {
            System.out.println("(lista vazia)");
            return;
        }
        for (Game g : games) System.out.println(g);
    }

    /** Filtra por categoria (case-insensitive). */
    public List<Game> filtrarPorCategoria(String categoria) {
        List<Game> out = new ArrayList<>();
        for (Game g : games) {
            if (g.getCategoria().equalsIgnoreCase(categoria)) out.add(g);
        }
        return out;
    }

    /** Filtra por faixa de preço [min, max]. */
    public List<Game> filtrarPorPreco(double min, double max) {
        List<Game> out = new ArrayList<>();
        for (Game g : games) {
            if (g.getPreco() >= min && g.getPreco() <= max) out.add(g);
        }
        return out;
    }

    /** Salva todos os games no arquivo CSV. */
    public void salvarEmArquivo(String caminhoArquivo) throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(caminhoArquivo))) {
            // Cabeçalho (opcional)
            bw.write("nome;categoria;preco;avaliacao;dev;pais");
            bw.newLine();
            for (Game g : games) {
                bw.write(g.toCSV());
                bw.newLine();
            }
        }
    }

    /** Carrega games do arquivo CSV (substitui a lista atual). */
    public void carregarDeArquivo(String caminhoArquivo) throws IOException {
        games.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            boolean primeiro = true;
            while ((linha = br.readLine()) != null) {
                if (primeiro) { // pula cabeçalho, se houver
                    primeiro = false;
                    if (linha.toLowerCase(Locale.ROOT).startsWith("nome;")) continue;
                }
                if (linha.trim().isEmpty()) continue;
                games.add(Game.fromCSV(linha));
            }
        }
    }

    public int tamanho() { return games.size(); }
}

public class LojaMain {
    public static void main(String[] args) {
        try {
            LojaDeGames loja = new LojaDeGames();

            Desenvolvedor dev1 = new Desenvolvedor("Studio X", "Brasil");
            Desenvolvedor dev2 = new Desenvolvedor("NovaPixel", "Canadá");
            Desenvolvedor dev3 = new Desenvolvedor("IndieSun", "EUA");

            Game g1 = new Game("Corrida Turbo", "Corrida", 149.90, dev1);
            Game g2 = new Game("Espadas & Magia", "RPG", 199.00, dev2);
            Game g3 = new Game("Galáxia 9", "Ação", 129.99, dev3);
            Game g4 = new Game("Fazendinha Chill", "Simulação", 79.50, dev3);

            g1.avaliar(5);
            g2.avaliar(4);
            g3.avaliar(3);
            // g4 sem avaliação

            // Descontos (exemplo)
            g2.aplicarDesconto(10); // 10% de desconto
            g4.aplicarDesconto(5);  // 5% de desconto

            loja.adicionarGame(g1);
            loja.adicionarGame(g2);
            loja.adicionarGame(g3);
            loja.adicionarGame(g4);

            System.out.println("=== Lista completa ===");
            loja.listarTodos();

            System.out.println("\n=== Filtro por categoria: RPG ===");
            for (Game g : loja.filtrarPorCategoria("RPG")) System.out.println(g);

            System.out.println("\n=== Filtro por preço: 80.00 a 150.00 ===");
            for (Game g : loja.filtrarPorPreco(80.00, 150.00)) System.out.println(g);

            // Persistência
            String caminho = "data/games.csv";
            System.out.println("\nSalvando em arquivo: " + caminho);
            loja.salvarEmArquivo(caminho);

            // Demonstração de carga
            LojaDeGames outra = new LojaDeGames();
            System.out.println("Carregando do arquivo: " + caminho);
            outra.carregarDeArquivo(caminho);

            System.out.println("\n=== Lista carregada do arquivo ===");
            outra.listarTodos();

        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
