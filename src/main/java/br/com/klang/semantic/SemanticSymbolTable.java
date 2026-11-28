
package br.com.klang.semantic;

import java.util.HashMap;
import java.util.Map;

public class SemanticSymbolTable {

    private final Map<String, SemanticSymbol> tabela;
    private final SemanticSymbolTable tabelaPai;

    public SemanticSymbolTable() {
        this(null);
    }

    public SemanticSymbolTable(SemanticSymbolTable tabelaPai) {
        this.tabela = new HashMap<>();
        this.tabelaPai = tabelaPai;
    }

    public boolean adicionar(SemanticSymbol simbolo) {

        String chave = simbolo.getNome().toLowerCase();

        if (tabela.containsKey(chave)) {
            return false;
        }

        tabela.put(chave, simbolo);

        return true;
    }

    // Busca primeiro no escopo atual.
    // Se não encontrar, procura nos escopos superiores.
    public SemanticSymbol buscar(String nome) {

        String chave = nome.toLowerCase();

        SemanticSymbol simbolo = tabela.get(chave);

        if (simbolo != null) {
            return simbolo;
        }

        if (tabelaPai != null) {
            return tabelaPai.buscar(nome);
        }

        return null;
    }

    // Verifica somente o escopo atual.
    public boolean contemLocal(String nome) {
        return tabela.containsKey(nome.toLowerCase());
    }

    // Verifica o escopo atual e os superiores.
    public boolean contem(String nome) {
        return buscar(nome) != null;
    }

    public Map<String, SemanticSymbol> getTabela() {
        return tabela;
    }

    public SemanticSymbolTable getTabelaPai() {
        return tabelaPai;
    }
}
