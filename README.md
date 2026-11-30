    PROGRAM TesteCompleto;

    VAR
    idade, contador: INTEGER;
    preco: REAL;
    inicial: CHAR;
    nome: STRING;

    CONST
    limite: INTEGER = 100;
    taxa = 2.5;

    BEGIN
    idade := 20;
    contador := 0;
    preco := 19.90;
    inicial := 'K';
    nome := 'KLang';

    idade := idade + 5;
    preco := preco * taxa;

    IF idade >= 18 THEN
        contador := contador + 1
    ELSE
        contador := 0;

    WHILE contador < 5 DO
        contador := contador + 1;

    REPEAT
        idade := idade - 1;
    UNTIL idade = 20;

    contador := limite;
    END.

    PROGRAM TesteErros;

    VAR
    idade: INTEGER;
    preco: REAL;
    nome: STRING;

    BEGIN
    idade := 10;

    preco := 'texto';

    inexistente := 50;

    idade := idade + desconhecida;

    nome := 100;

    @idade := 20;

    IF idade > 'abc' THEN
        idade := 5;

    WHILE idade < 20
        idade := idade + 1;

    preco := 10.5.8;

    idade := ;
    END.

=======================COMO BAIXAR E USAR KLANG=======================

Entre no seu repositório no GitHub.

Clique na aba Actions.

Na lateral esquerda, selecione Gerar instalador Windows.

Clique em Run workflow.

Aguarde o processo terminar.

Onde baixar o EXE?

Quando a execução terminar com sucesso:

Clique na execução concluída.

Desça até a seção Artifacts.

Clique em KlangCompiler-Windows.

Será baixado um arquivo ZIP.

Extraia o ZIP e procure o arquivo .exe.

Depois, dê dois cliques no instalador .exe para instalar o KLang.

Abra o Klang.

acesse: http://localhost:8080/
