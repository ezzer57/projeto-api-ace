# Arquitetura e decisões de projeto

![Arquitetura](uml/04-arquitetura.png)

## 1. Camadas (Clean Architecture)

A regra de dependência é: **as setas apontam para dentro**. `web` depende de `application`,
que depende de `domain`. O `domain` não depende de nada — nem de Spring, nem de JPA.
A `infrastructure` implementa as portas (interfaces) declaradas pelas camadas internas.

| Pacote | Responsabilidade | Depende de |
|---|---|---|
| `domain` | Entidades, regras de negócio, estratégias de movimentação, eventos, portas de repositório | — (Java puro) |
| `application` | Casos de uso: orquestram o domínio; declaram portas de transação e eventos | `domain` |
| `web` | Controllers REST, DTOs, validação de entrada, tradução de erros para HTTP | `application`, `domain` |
| `infrastructure` | JPA/PostgreSQL, Spring (transação, eventos), configuração e injeção de dependência | todas |

**Por que separar entidade de domínio e entidade JPA?** Para que as regras (ex.: "não vender
mais que o saldo") possam ser testadas sem banco nem Spring, e para que trocar o banco ou o
framework não toque no núcleo. O custo é ter mapeadores (`*Entity.de()` / `paraDominio()`),
aceitável no tamanho deste MVP.

## 2. DDD (noções aplicadas)

- **Linguagem ubíqua:** nomes do negócio da loja — grade, variação, SKU, entrada, saída, perda,
  ajuste de inventário, estoque mínimo.
- **Agregados:** `Produto` (dados comerciais) e `Variacao` (saldo) são raízes separadas;
  referenciam-se **por ID**, não por objeto. Assim, registrar uma venda trava só a variação, não o
  produto inteiro.
- **Repositórios** como portas do domínio (`domain.repository`).
- **Evento de domínio:** `EstoqueBaixoEvent`.
- **Objeto imutável:** `Movimentacao` é um `record` — histórico não se edita.

## 3. Princípios SOLID

| Princípio | Onde aparece |
|---|---|
| **S** — Responsabilidade única | Cada service cuida de um assunto; `Variacao` só cuida do saldo; `TratadorDeErros` só traduz erros. |
| **O** — Aberto/fechado | Novo tipo de movimentação = nova classe `RegraDeMovimentacao`, sem alterar `MovimentacaoService`. Novo alerta (ex.: WhatsApp) = novo ouvinte, sem alterar o caso de uso. |
| **L** — Substituição de Liskov | Qualquer `RegraDeMovimentacao` pode ser usada pelo catálogo; qualquer implementação de `*Repository` (JPA ou em memória nos testes) funciona igual. |
| **I** — Segregação de interfaces | Portas pequenas e específicas: `ExecutorTransacional`, `PublicadorDeEventos`, um repositório por agregado. |
| **D** — Inversão de dependência | Casos de uso dependem de interfaces; as implementações concretas são injetadas em `CasosDeUsoConfig`. |

## 4. Padrões GoF

| Padrão | Classes | Problema resolvido |
|---|---|---|
| **Strategy** | `RegraDeMovimentacao` + `EntradaPorCompra`, `SaidaPorVenda`, `DevolucaoDeCliente`, `SaidaPorPerda`, `AjusteDeInventario` | Cada tipo de movimentação altera o saldo de um jeito e tem validações próprias. Evita um `switch` gigante no caso de uso. |
| **Factory (registro de estratégias)** | `CatalogoDeRegras` | Entrega a estratégia certa para cada `TipoMovimentacao` e garante que não haja duplicidade. |
| **Observer** | `PublicadorDeEventos` → `SpringPublicadorDeEventos` → `AlertaEstoqueBaixoListener` | Quando o estoque fica baixo, os interessados reagem sem que o caso de uso os conheça. |
| **Adapter** | `*RepositoryAdapter`, `TransacaoSpringAdapter` | Adaptam Spring Data e `TransactionTemplate` às portas do domínio/aplicação. |

## 5. Padrões GRASP

| Padrão | Onde |
|---|---|
| **Information Expert** | `Produto.margemPercentual()`, `Variacao.isEstoqueBaixo()` e `sugestaoDeReposicao()` — quem tem os dados faz o cálculo. |
| **Creator** | `Produto.criarVariacao()` — o produto cria suas variações (e gera o SKU). |
| **Controller** | Controllers REST recebem a requisição; `MovimentacaoService` coordena o caso de uso. |
| **Low Coupling / High Cohesion** | Agregados por ID, portas pequenas, uma responsabilidade por classe. |
| **Polymorphism** | Estratégias de movimentação. |
| **Pure Fabrication** | Repositórios, `CatalogoDeRegras`, `TratadorDeErros` — classes que não existem no negócio, mas organizam o software. |
| **Indirection** | Portas entre aplicação e infraestrutura; publicador de eventos entre caso de uso e ouvintes. |

## 6. Outras decisões

- **Concorrência (RNF06):** `buscarPorIdParaAtualizacao` faz `SELECT ... FOR UPDATE`. Duas vendas
  simultâneas da última peça não deixam o saldo negativo: a segunda espera e recebe 422.
- **Transação:** registrar movimentação = atualizar saldo + gravar histórico + publicar evento,
  tudo ou nada.
- **Erros:** formato Problem Details (RFC 7807). 400 = dados inválidos, 404 = não encontrado,
  409 = conflito no banco, 422 = regra de negócio violada.
- **Banco versionado:** Flyway (`V1` esquema, `V2` dados fictícios de demonstração) e
  `ddl-auto: validate`, que impede o Hibernate de alterar o banco por conta própria.
- **Defesa em profundidade:** as regras estão no domínio e também como restrições no banco
  (`CHECK quantidade >= 0`, índice único de grade, SKU único).
