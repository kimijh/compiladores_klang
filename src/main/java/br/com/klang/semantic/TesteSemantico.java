
package br.com.klang.semantic;

public class TesteSemantico {

    public static void main(String[] args) {

        testar(
            "TESTE 1 - EXPRESSOES E ATRIBUICOES",
            """
            PROGRAM Teste1;

            VAR
                idade: INTEGER;
                preco, taxa: REAL;

            CONST
                limite: INTEGER = 100;
                titulo = 'KLang';

            BEGIN
                idade := 10 + 5;
                preco := 10 + 5.5;
                idade := 10 + 'texto';
                preco := 10 * taxa;
                idade := (10 + 5);
            END.
            """
        );

        testar(
            "TESTE 2 - IDENTIFICADORES",
            """
            PROGRAM Teste2;

            VAR
                idade: INTEGER;
                preco: REAL;
                idade: REAL;

            BEGIN
                idade := 10;
                altura := 1.80;
                preco := valor;
            END.
            """
        );

        testar(
            "TESTE 3 - CONSTANTES",
            """
            PROGRAM Teste3;

            VAR
                idade: INTEGER;

            CONST
                limite: INTEGER = 100;

            BEGIN
                idade := limite;
                limite := 200;
            END.
            """
        );

        testar(
            "TESTE 4 - CONDICOES",
            """
            PROGRAM Teste4;

            VAR
                idade: INTEGER;
                nome: STRING;

            BEGIN
                IF idade > 18 THEN
                    idade := 20;

                IF nome > idade THEN
                    idade := 10;

                WHILE idade < 30 DO
                    idade := idade + 1;
            END.
            """
        );

        testar(
    "TESTE 5 - CONDICOES COMPLEXAS",
    """
    PROGRAM Teste5;

    VAR
        idade: INTEGER;
        preco: REAL;
        nome: STRING;

    BEGIN
        IF idade + 10 > 18 THEN
            idade := 20;

        IF preco * 2.5 > idade + 5 THEN
            idade := 30;

        IF nome > (idade + 10) THEN
            idade := 40;
    END.
    """
);
    }

    private static void testar(String titulo, String codigo) {

        SemanticAnalyzer analisador =
                new SemanticAnalyzer(codigo);

        analisador.analisar();

        System.out.println();
        System.out.println("==================================");
        System.out.println(titulo);
        System.out.println("==================================");

        if (analisador.getErros().isEmpty()) {

            System.out.println("Nenhum erro semantico!");

        } else {

            for (String erro : analisador.getErros()) {
                System.out.println(erro);
            }
        }

        System.out.println();
        System.out.println("===== SIMBOLOS =====");

        analisador.getTabela().getTabela().forEach(
            (nome, simbolo) -> {

                System.out.println(
                    nome
                    + " | Tipo: " + simbolo.getTipo()
                    + " | Categoria: " + simbolo.getCategoria()
                );
            }
        );
    }
}
