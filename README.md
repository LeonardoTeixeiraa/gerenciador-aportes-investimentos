# Gerenciador de Fluxo de Investimentos

Aplicativo Android, desenvolvido em Kotlin, para registrar e acompanhar o fluxo de dinheiro de uma carteira de investimentos, separando aportes de dinheiro novo de simples realocações entre ativos.

O aplicativo registra cada movimentação com um tipo de operação bem definido e calcula o aporte líquido do mês, considerando apenas o dinheiro que de fato entrou ou saiu da carteira.

| Tipo de operação | Descrição |
|---|---|
| APORTE | Dinheiro novo, vindo da conta corrente |
| RESGATE | Dinheiro que saiu da carteira para a conta corrente |
| REALOCACAO | Dinheiro que mudou de lugar dentro da carteira |
| REINVESTIMENTO | Proventos reinvestidos na própria carteira |

Aporte líquido = total de aportes - total de resgates

## Funcionalidades

- Cadastro de movimentações com valor, tipo de operação, categoria, ativo e descrição.
- Validação dos dados de entrada antes da gravação (valor positivo, tipo e categoria selecionados).
- Resumo mensal com totais por tipo de operação e cálculo do aporte líquido.
- Filtrar os resultados por mês no ano corrente.
- Persistência local em banco de dados SQLite.

## Tecnologias

- Kotlin
- Android Studio
- SQLite

## Modelo de dados

O banco utiliza uma única tabela, `movimentacao`.

| Campo | Tipo | Descrição |
|---|---|---|
| `_id` | INTEGER (chave primária, autoincremento) | Identificador do registro |
| `valor` | REAL (obrigatório) | Valor da movimentação em reais |
| `tipo_operacao` | TEXT (obrigatório) | APORTE, RESGATE, REALOCACAO ou REINVESTIMENTO |
| `categoria` | TEXT (obrigatório) | RENDA_VARIAVEL, RENDA_FIXA, RESERVA ou OUTROS |
| `ativo` | TEXT (opcional) | Nome ou código do ativo (por exemplo, um fundo imobiliário) |
| `descricao` | TEXT (opcional) | Observação livre sobre a movimentação |
| `data_operacao` | TEXT (obrigatório) | Data da operação no formato `yyyy-MM-dd` |


## Estrutura do projeto

```
app/src/main/
  java/com/example/gerenciador_fluxo_investimentos/
    CadastroActivity.kt     Tela de cadastro de movimentações
    ResultadoActivity.kt    Tela de resumo mensal
    MainActivity            Tela inicial
    MetaActivity            Tela de definição de meta mensal de aporte
    HistoricoActivity       Tela de histórico de movimentações com filtros por tipo de operação
  res/layout/               Layouts XML das telas
  res/values/               Strings e listas (meses e categorias)
```

## Como executar

1. Clone o repositório:
   ```
   git clone https://github.com/LeonardoTeixeiraa/gerenciador-aportes-investimentos.git
   ```
2. Abra a pasta do projeto no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Execute em um emulador ou em um dispositivo físico com depuração USB ativada.

## Autor

Leonardo Teixeira

LinkedIn: https://www.linkedin.com/in/leonardoteixeiras/  
GitHub: https://github.com/LeonardoTeixeiraa
