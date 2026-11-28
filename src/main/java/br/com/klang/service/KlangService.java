
package br.com.klang.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import br.com.klang.lexer.Lexer;
import br.com.klang.lexer.Token;
import br.com.klang.parser.Parser;
import br.com.klang.semantic.SemanticAnalyzer;

@Service
public class KlangService {

    public ResultadoAnalise analisar(String codigo) {

        if (codigo == null || codigo.isBlank()) {
            return new ResultadoAnalise(
                false,
                List.of("O código-fonte está vazio."),
                List.of(),
                List.of(),
                List.of(),
                List.of()
            );
        }

        // 1. Coleta os tokens
        Lexer lexerTokens = new Lexer(codigo);

        List<Token> tokens = new ArrayList<>();

        Token token;

        while ((token = lexerTokens.nextToken()) != null) {
            tokens.add(token);
        }

        // 2. Análise léxica e sintática
        Lexer lexer = new Lexer(codigo);

        Parser parser = new Parser(lexer);

        parser.analisarSemImprimir();

        List<String> errosLexicos =
            new ArrayList<>(lexer.getErros());

        List<String> errosSintaticos =
            new ArrayList<>(parser.getErros());

        List<String> warnings =
            new ArrayList<>(parser.getWarnings());

        // 3. Análise semântica
        List<String> errosSemanticos = new ArrayList<>();

        if (errosLexicos.isEmpty()
                && errosSintaticos.isEmpty()) {

            SemanticAnalyzer semantico =
                new SemanticAnalyzer(codigo);

            semantico.analisar();

            errosSemanticos.addAll(semantico.getErros());
        }

        // 4. Resultado
        boolean sucesso =
            errosLexicos.isEmpty()
            && errosSintaticos.isEmpty()
            && errosSemanticos.isEmpty();

        return new ResultadoAnalise(
            sucesso,
            errosLexicos,
            errosSintaticos,
            errosSemanticos,
            warnings,
            tokens
        );
    }

    public record ResultadoAnalise(
        boolean sucesso,
        List<String> errosLexicos,
        List<String> errosSintaticos,
        List<String> errosSemanticos,
        List<String> warnings,
        List<Token> tokens
    ) {}
}
