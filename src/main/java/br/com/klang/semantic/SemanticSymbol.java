
package br.com.klang.semantic;

public class SemanticSymbol {

    private final String nome;
    private final SemanticType tipo;
    private final String categoria;
    private final boolean constante;
    private final int linha;
    private final int coluna;

    public SemanticSymbol(
            String nome,
            SemanticType tipo,
            String categoria,
            boolean constante,
            int linha,
            int coluna) {

        this.nome = nome;
        this.tipo = tipo;
        this.categoria = categoria;
        this.constante = constante;
        this.linha = linha;
        this.coluna = coluna;
    }

    public String getNome() {
        return nome;
    }

    public SemanticType getTipo() {
        return tipo;
    }

    public String getCategoria() {
        return categoria;
    }

    public boolean isConstante() {
        return constante;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }
}
