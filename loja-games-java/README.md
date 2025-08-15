# Loja de Games (Java) — Exemplo Didático

Este projeto implementa:
1. Avaliação de games (1 a 5 estrelas).
2. Filtros por categoria e faixa de preço.
3. Classe `Desenvolvedor` associada aos games.
4. Sistema de descontos.
5. Persistência em arquivo CSV.

## Estrutura
```
loja-games-java/
 ├─ src/
 │   └─ LojaMain.java
 ├─ data/
 │   └─ games.csv   (gerado na primeira execução)
 └─ README.md
```

## Compilar
No terminal, dentro da pasta raiz do projeto:
```
javac src/LojaMain.java
```

## Executar
```
java -cp src LojaMain
```

O programa listará os games, aplicará filtros, salvará em `data/games.csv` e carregará novamente do arquivo.
