
package br.com.klang.semantic;

import java.util.ArrayList;
import java.util.List;

import br.com.klang.lexer.Keyword;
import br.com.klang.lexer.Lexer;
import br.com.klang.lexer.Token;
import br.com.klang.lexer.TokenType;

public class SemanticAnalyzer {

    private final List<Token> tokens;
    private final List<String> erros;
    private final List<String> errosLexicos;
    private final SemanticSymbolTable tabela;

    public SemanticAnalyzer(String codigo) {

        tokens = new ArrayList<>();
        erros = new ArrayList<>();
        errosLexicos = new ArrayList<>();
        tabela = new SemanticSymbolTable();

        Lexer lexer = new Lexer(codigo);

        Token token;

        while ((token = lexer.nextToken()) != null) {
            tokens.add(token);
        }

        errosLexicos.addAll(lexer.getErros());
    }

    public List<String> getErros() {
        return erros;
    }

    public SemanticSymbolTable getTabela() {
        return tabela;
    }

    // ==========================================
    // ANÁLISE PRINCIPAL
    // ==========================================

    public void analisar() {

    erros.clear();
    erros.addAll(errosLexicos);

    analisarFuncoesEParametros();
    analisarDeclaracoes();
    analisarAtribuicoes();
    analisarCondicoes();
}

    // ==========================================
    // DECLARAÇÕES
    // ==========================================

    private void analisarDeclaracoes() {

        for (int i = 0; i < tokens.size(); i++) {

            Token token = tokens.get(i);

            if (ehKeyword(token, Keyword.VAR)) {
                i = analisarVariaveis(i + 1);
            }

            else if (ehKeyword(token, Keyword.CONST)) {
                i = analisarConstantes(i + 1);
            }
        }
    }


private void analisarFuncoesEParametros() {

    for (int i = 0; i < tokens.size(); i++) {

        Token token = tokens.get(i);

        boolean function = ehKeyword(token, Keyword.FUNCTION);
        boolean procedure = ehKeyword(token, Keyword.PROCEDURE);

        if (!function && !procedure) {
            continue;
        }

        if (i + 1 >= tokens.size()
                || tokens.get(i + 1).tipo != TokenType.ID) {
            continue;
        }

        Token nome = tokens.get(i + 1);

        SemanticType tipoRetorno = SemanticType.UNKNOWN;

        int posicao = i + 2;

        // Procura os parâmetros.
        if (posicao < tokens.size()
                && tokens.get(posicao).tipo == TokenType.ABRE_PARENTESES) {

            posicao++;

            while (posicao < tokens.size()
                    && tokens.get(posicao).tipo != TokenType.FECHA_PARENTESES) {

                List<Token> parametros = new ArrayList<>();

                // Identificadores do parâmetro.
                while (posicao < tokens.size()
                        && tokens.get(posicao).tipo == TokenType.ID) {

                    parametros.add(tokens.get(posicao++));

                    if (posicao < tokens.size()
                            && tokens.get(posicao).tipo == TokenType.VIRGULA) {
                        posicao++;
                    } else {
                        break;
                    }
                }

                // Dois pontos antes do tipo.
                if (posicao < tokens.size()
                        && tokens.get(posicao).tipo == TokenType.DOIS_PONTOS) {

                    posicao++;

                    if (posicao < tokens.size()) {

                        SemanticType tipoParametro =
                                obterTipo(tokens.get(posicao));

                        posicao++;

                        for (Token parametro : parametros) {

                            adicionarSimbolo(
                                new SemanticSymbol(
                                    parametro.lexema,
                                    tipoParametro,
                                    "PARAMETRO",
                                    false,
                                    parametro.linha,
                                    parametro.coluna
                                )
                            );
                        }
                    }
                }

                // Próximo grupo de parâmetros.
                if (posicao < tokens.size()
                        && tokens.get(posicao).tipo == TokenType.PONTO_E_VIRGULA) {
                    posicao++;
                } else if (posicao < tokens.size()
                        && tokens.get(posicao).tipo != TokenType.FECHA_PARENTESES) {
                    break;
                }
            }

            if (posicao < tokens.size()
                    && tokens.get(posicao).tipo == TokenType.FECHA_PARENTESES) {
                posicao++;
            }
        }

        // Obtém o tipo de retorno da FUNCTION.
        if (function
                && posicao < tokens.size()
                && tokens.get(posicao).tipo == TokenType.DOIS_PONTOS) {

            posicao++;

            if (posicao < tokens.size()) {
                tipoRetorno = obterTipo(tokens.get(posicao));
            }
        }

        String categoria = function ? "FUNCAO" : "PROCEDURE";

        adicionarSimbolo(
            new SemanticSymbol(
                nome.lexema,
                tipoRetorno,
                categoria,
                false,
                nome.linha,
                nome.coluna
            )
        );
    }
}


    // ==========================================
    // VARIÁVEIS
    // ==========================================

    private int analisarVariaveis(int inicio) {

        int i = inicio;

        while (i < tokens.size()
                && tokens.get(i).tipo == TokenType.ID) {

            List<Token> identificadores = new ArrayList<>();

            identificadores.add(tokens.get(i++));

            while (i < tokens.size()
                    && tokens.get(i).tipo == TokenType.VIRGULA) {

                i++;

                if (i < tokens.size()
                        && tokens.get(i).tipo == TokenType.ID) {

                    identificadores.add(tokens.get(i++));

                } else {
                    break;
                }
            }

            if (i >= tokens.size()
                    || tokens.get(i).tipo != TokenType.DOIS_PONTOS) {
                break;
            }

            i++;

            if (i >= tokens.size()) {
                break;
            }

            SemanticType tipo = obterTipo(tokens.get(i));

            if (tipo == SemanticType.UNKNOWN) {
                break;
            }

            i++;

            for (Token identificador : identificadores) {

                SemanticSymbol simbolo = new SemanticSymbol(
                    identificador.lexema,
                    tipo,
                    "VARIAVEL",
                    false,
                    identificador.linha,
                    identificador.coluna
                );

                adicionarSimbolo(simbolo);
            }

            while (i < tokens.size()
                    && tokens.get(i).tipo != TokenType.PONTO_E_VIRGULA) {
                i++;
            }

            if (i < tokens.size()) {
                i++;
            }
        }

        return i - 1;
    }

    // ==========================================
    // CONSTANTES
    // ==========================================

    private int analisarConstantes(int inicio) {

        int i = inicio;

        while (i < tokens.size()
                && tokens.get(i).tipo == TokenType.ID) {

            Token identificador = tokens.get(i++);

            SemanticType tipoDeclarado = SemanticType.UNKNOWN;

            if (i < tokens.size()
                    && tokens.get(i).tipo == TokenType.DOIS_PONTOS) {

                i++;

                if (i >= tokens.size()) {
                    break;
                }

                tipoDeclarado = obterTipo(tokens.get(i++));
            }

            if (i >= tokens.size()
                    || tokens.get(i).tipo != TokenType.IGUAL) {
                break;
            }

            i++;

            int inicioValor = i;

            while (i < tokens.size()
                    && tokens.get(i).tipo != TokenType.PONTO_E_VIRGULA) {
                i++;
            }

            SemanticType tipoValor = inferirExpressao(inicioValor, i);

            if (tipoDeclarado == SemanticType.UNKNOWN) {

                tipoDeclarado = tipoValor;

            } else if (!tipoDeclarado.compativelCom(tipoValor)) {

                registrarErro(
                    identificador,
                    "tipo incompatível na declaração da constante '"
                    + identificador.lexema
                    + "'. Esperado " + tipoDeclarado
                    + ", encontrado " + tipoValor + "."
                );
            }

            SemanticSymbol simbolo = new SemanticSymbol(
                identificador.lexema,
                tipoDeclarado,
                "CONSTANTE",
                true,
                identificador.linha,
                identificador.coluna
            );

            adicionarSimbolo(simbolo);

            if (i < tokens.size()) {
                i++;
            }
        }

        return i - 1;
    }

    // ==========================================
    // ATRIBUIÇÕES
    // ==========================================

    private void analisarAtribuicoes() {

        for (int i = 0; i < tokens.size() - 1; i++) {

            Token identificador = tokens.get(i);

            if (identificador.tipo != TokenType.ID) {
                continue;
            }

            int posicaoAtribuicao = i + 1;

            // Acesso a vetor: ID[expr] := expr
            if (posicaoAtribuicao < tokens.size()
                    && tokens.get(posicaoAtribuicao).tipo
                    == TokenType.ABRE_COLCHETE) {

                posicaoAtribuicao++;

                while (posicaoAtribuicao < tokens.size()
                        && tokens.get(posicaoAtribuicao).tipo
                        != TokenType.FECHA_COLCHETE) {
                    posicaoAtribuicao++;
                }

                if (posicaoAtribuicao < tokens.size()) {
                    posicaoAtribuicao++;
                }
            }

            if (posicaoAtribuicao >= tokens.size()
                    || tokens.get(posicaoAtribuicao).tipo
                    != TokenType.ATRIBUICAO) {
                continue;
            }

            SemanticSymbol simbolo = tabela.buscar(
                identificador.lexema
            );

            if (simbolo == null) {

    registrarErro(
        identificador,
        "variável '" + identificador.lexema
        + "' não foi declarada."
    );

    continue;
}

if (simbolo.getCategoria().equals("PROCEDURE")) {

    registrarErro(
        identificador,
        "não é permitido atribuir valor a uma procedure."
    );

    continue;
}

            if (simbolo.isConstante()) {

                registrarErro(
                    identificador,
                    "não é permitido modificar a constante '"
                    + identificador.lexema + "'."
                );

                continue;
            }

            int inicioExpressao = posicaoAtribuicao + 1;
            int fimExpressao = encontrarFimExpressao(inicioExpressao);

            SemanticType tipoExpressao = inferirExpressao(
                inicioExpressao,
                fimExpressao
            );

            if (tipoExpressao != SemanticType.INCOMPATIBLE && !simbolo.getTipo().compativelCom(tipoExpressao)) {
                registrarErro(
                    identificador,
                    "atribuição incompatível. A variável '"
                    + identificador.lexema
                    + "' é do tipo " + simbolo.getTipo()
                    + ", mas recebeu uma expressão do tipo "
                    + tipoExpressao + "."
                );
            }
        }
    }


// ==========================================
// ANÁLISE DE CONDIÇÕES
// ==========================================

private void analisarCondicoes() {

    for (int i = 0; i < tokens.size(); i++) {

        Token token = tokens.get(i);

        boolean condicao = ehKeyword(token, Keyword.IF)
                || ehKeyword(token, Keyword.WHILE)
                || ehKeyword(token, Keyword.UNTIL);

        if (!condicao) {
            continue;
        }

        int inicio = i + 1;
        int fim = inicio;

        while (fim < tokens.size()) {

            Token atual = tokens.get(fim);

            if (ehKeyword(token, Keyword.IF)
                    && ehKeyword(atual, Keyword.THEN)) {
                break;
            }

            if (ehKeyword(token, Keyword.WHILE)
                    && ehKeyword(atual, Keyword.DO)) {
                break;
            }

            if (ehKeyword(token, Keyword.UNTIL)
                    && atual.tipo == TokenType.PONTO_E_VIRGULA) {
                break;
            }

            fim++;
        }

        verificarComparacoes(inicio, fim);
    }
}

// ==========================================
// VERIFICAÇÃO DOS OPERANDOS
// ==========================================

private void verificarComparacoes(int inicio, int fim) {

    for (int i = inicio; i < fim; i++) {

        Token operador = tokens.get(i);

        boolean comparacao =
                operador.tipo == TokenType.IGUAL
                || operador.tipo == TokenType.DIFERENTE
                || operador.tipo == TokenType.MENOR
                || operador.tipo == TokenType.MENOR_IGUAL
                || operador.tipo == TokenType.MAIOR
                || operador.tipo == TokenType.MAIOR_IGUAL;

        if (!comparacao) {
            continue;
        }

        SemanticType esquerda = SemanticType.UNKNOWN;
        SemanticType direita = SemanticType.UNKNOWN;

        // Procura o operando à esquerda.
        for (int j = i - 1; j >= inicio; j--) {

            esquerda = inferirTipo(tokens.get(j));

            if (esquerda != SemanticType.UNKNOWN) {
                break;
            }
        }

        // Procura o operando à direita.
        for (int j = i + 1; j < fim; j++) {

            direita = inferirTipo(tokens.get(j));

            if (direita != SemanticType.UNKNOWN) {
                break;
            }
        }

        if (esquerda == SemanticType.UNKNOWN
                || direita == SemanticType.UNKNOWN) {
            continue;
        }

        boolean compativeis =
                esquerda == direita
                || (ehNumerico(esquerda)
                && ehNumerico(direita));

        if (!compativeis) {

            registrarErro(
                operador,
                "comparação entre tipos incompatíveis: "
                + esquerda + " e " + direita + "."
            );
        }
    }
}

    // ==========================================
    // FINAL DA EXPRESSÃO
    // ==========================================

    private int encontrarFimExpressao(int inicio) {

        int parenteses = 0;
        int colchetes = 0;

        for (int i = inicio; i < tokens.size(); i++) {

            Token token = tokens.get(i);

            if (token.tipo == TokenType.ABRE_PARENTESES) {
                parenteses++;
            }

            else if (token.tipo == TokenType.FECHA_PARENTESES) {

                if (parenteses == 0) {
                    return i;
                }

                parenteses--;
            }

            else if (token.tipo == TokenType.ABRE_COLCHETE) {
                colchetes++;
            }

            else if (token.tipo == TokenType.FECHA_COLCHETE) {
                colchetes--;
            }

            if (parenteses == 0 && colchetes == 0
                    && token.tipo == TokenType.PONTO_E_VIRGULA) {
                return i;
            }
        }

        return tokens.size();
    }

// ==========================================
// INFERÊNCIA DE TIPOS DAS EXPRESSÕES
// ==========================================

private SemanticType inferirExpressao(int inicio) {

    int fim = encontrarFimExpressao(inicio);

    return inferirExpressao(inicio, fim);
}

private SemanticType inferirExpressao(int inicio, int fim) {

    SemanticType resultado = SemanticType.UNKNOWN;

    for (int i = inicio; i < fim; i++) {

        Token token = tokens.get(i);

        if (token.tipo == TokenType.PONTO_E_VIRGULA) {
            break;
        }

        // Ignora operadores de comparação e lógicos
        // na determinação do tipo aritmético.
        if (token.tipo == TokenType.IGUAL
                || token.tipo == TokenType.DIFERENTE
                || token.tipo == TokenType.MENOR
                || token.tipo == TokenType.MENOR_IGUAL
                || token.tipo == TokenType.MAIOR
                || token.tipo == TokenType.MAIOR_IGUAL) {
            return SemanticType.BOOLEAN;
        }

        if (token.tipo == TokenType.KEYWORD
                && (token.keyword == Keyword.E
                || token.keyword == Keyword.OU)) {
            return SemanticType.BOOLEAN;
        }

        // Verifica identificadores utilizados.
        if (token.tipo == TokenType.ID) {

            boolean chamadaFuncao =
                    i + 1 < tokens.size()
                    && tokens.get(i + 1).tipo
                    == TokenType.ABRE_PARENTESES;

            SemanticSymbol simbolo = tabela.buscar(
                    token.lexema
            );

            if (simbolo == null && !chamadaFuncao) {

                registrarErro(
                        token,
                        "identificador '" + token.lexema
                        + "' não foi declarado."
                );

                resultado = SemanticType.INCOMPATIBLE;
                continue;
            }
        }

        SemanticType tipoAtual = inferirTipo(token);

        if (tipoAtual == SemanticType.UNKNOWN) {
            continue;
        }

        if (resultado == SemanticType.UNKNOWN) {

            resultado = tipoAtual;

        } else if (resultado == SemanticType.INCOMPATIBLE) {

            continue;

        } else if (ehNumerico(resultado)
                && ehNumerico(tipoAtual)) {

            if (resultado == SemanticType.REAL
                    || tipoAtual == SemanticType.REAL) {

                resultado = SemanticType.REAL;
            }

        } else if (resultado != tipoAtual) {

            resultado = SemanticType.INCOMPATIBLE;
        }
    }

    // Verifica operações aritméticas.
    for (int i = inicio; i < fim; i++) {

        Token operador = tokens.get(i);

        if (operador.tipo == TokenType.PONTO_E_VIRGULA) {
            break;
        }

        if (operador.tipo == TokenType.MAIS
                || operador.tipo == TokenType.MENOS
                || operador.tipo == TokenType.MULTIPLICACAO
                || operador.tipo == TokenType.DIVISAO) {

            SemanticType esquerda = SemanticType.UNKNOWN;
            SemanticType direita = SemanticType.UNKNOWN;

            for (int j = i - 1; j >= inicio; j--) {

                esquerda = inferirTipo(tokens.get(j));

                if (esquerda != SemanticType.UNKNOWN) {
                    break;
                }
            }

            for (int j = i + 1; j < tokens.size(); j++) {

                Token proximo = tokens.get(j);

                if (proximo.tipo == TokenType.PONTO_E_VIRGULA) {
                    break;
                }

                direita = inferirTipo(proximo);

                if (direita != SemanticType.UNKNOWN) {
                    break;
                }
            }

            if (esquerda != SemanticType.UNKNOWN
                    && direita != SemanticType.UNKNOWN
                    && (!ehNumerico(esquerda)
                    || !ehNumerico(direita))) {

                registrarErro(
                        operador,
                        "operação aritmética entre tipos incompatíveis: "
                        + esquerda + " e " + direita + "."
                );

                resultado = SemanticType.INCOMPATIBLE;
            }
        }
    }

    return resultado;
}

// ==========================================
// INFERÊNCIA DE UM TOKEN
// ==========================================

private SemanticType inferirTipo(Token token) {

    if (token.tipo == TokenType.NUM) {

        if (token.lexema.contains(".")) {
            return SemanticType.REAL;
        }

        return SemanticType.INTEGER;
    }

    if (token.tipo == TokenType.LITERAL) {

        if (token.lexema.length() == 3) {
            return SemanticType.CHAR;
        }

        return SemanticType.STRING;
    }

    if (token.tipo == TokenType.ID) {

        SemanticSymbol simbolo = tabela.buscar(
                token.lexema
        );

        if (simbolo != null) {
            return simbolo.getTipo();
        }
    }

    return SemanticType.UNKNOWN;
}


    // ==========================================
    // UTILITÁRIOS
    // ==========================================

    private SemanticType obterTipo(Token token) {

        if (token.tipo != TokenType.KEYWORD) {
            return SemanticType.UNKNOWN;
        }

        return SemanticType.fromName(token.lexema);
    }

    private boolean ehNumerico(SemanticType tipo) {

        return tipo == SemanticType.INTEGER
                || tipo == SemanticType.REAL;
    }

    private boolean ehKeyword(Token token, Keyword keyword) {

        return token.tipo == TokenType.KEYWORD
                && token.keyword == keyword;
    }

    private void adicionarSimbolo(SemanticSymbol simbolo) {

        if (!tabela.adicionar(simbolo)) {

            registrarErro(
                simbolo.getLinha(),
                simbolo.getColuna(),
                "identificador '" + simbolo.getNome()
                + "' já foi declarado."
            );
        }
    }

    private void registrarErro(Token token, String mensagem) {

        registrarErro(
            token.linha,
            token.coluna,
            mensagem
        );
    }

    private void registrarErro(
            int linha,
            int coluna,
            String mensagem) {

        erros.add(
            "Erro semântico na linha "
            + linha
            + ", coluna "
            + coluna
            + ": "
            + mensagem
        );
    }
}
