
package br.com.klang.service;

public class TesteIntegracao {

    public static void main(String[] args) {

        KlangService service = new KlangService();

        String codigo = """
            PROGRAM Teste;

            VAR
                idade: INTEGER;
                preco: REAL;

            CONST
                limite: INTEGER = 100;

            BEGIN
                idade := 10;
                preco := 15.5;
                idade := 'texto';
                altura := 1;
                limite := 200;
            END.
            """;

        KlangService.ResultadoAnalise resultado =
            service.analisar(codigo);

        System.out.println("===== RESULTADO DA ANALISE =====");

        System.out.println("\nSUCESSO: " + resultado.sucesso());

        System.out.println("\nERROS LEXICOS:");
        resultado.errosLexicos().forEach(System.out::println);

        System.out.println("\nERROS SINTATICOS:");
        resultado.errosSintaticos().forEach(System.out::println);

        System.out.println("\nERROS SEMANTICOS:");
        resultado.errosSemanticos().forEach(System.out::println);

        System.out.println("\nWARNINGS:");
        resultado.warnings().forEach(System.out::println);
    }
}
