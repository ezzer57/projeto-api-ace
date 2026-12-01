# William Modas — API de Estoque

MVP de API RESTful para controle de estoque da **William Modas**, loja de roupas de gestão familiar.
Projeto da **ACE 8 — Análise e Projeto de Sistemas II** do curso de Sistemas de Informação da
UniCatólica (2026.2).

## O problema

A loja já usa um sistema básico de vendas, mas não controla o estoque por **tamanho e cor**, não
registra **quem tirou uma peça do estoque e por quê** e decide a reposição "no olho". Resultado:
falta do tamanho que mais vende, peça que não sai ocupando a prateleira e perdas (defeito,
avaria) que nunca aparecem.

## O que a API faz

- Cadastro de **categorias, fornecedores e produtos** (com preço de custo, preço de venda e margem).
- **Grade por variação:** cada combinação tamanho + cor tem SKU próprio, saldo e estoque mínimo.
- **Movimentações rastreáveis:** entrada por compra, saída por venda, devolução, perda e ajuste de
  inventário, sempre com saldo anterior/posterior, motivo, responsável e data/hora.
- **Relatórios:** estoque baixo com sugestão de reposição, valor parado em estoque e produtos sem
  venda há N dias.
- **Alerta automático** quando uma movimentação deixa a variação abaixo do mínimo.

Requisitos completos: [docs/requisitos.md](docs/requisitos.md) ·
Arquitetura, SOLID e padrões: [docs/arquitetura.md](docs/arquitetura.md)

## Tecnologias

Java 21 · Spring Boot 3.5 (Web, Validation, Data JPA) · PostgreSQL 16 · Flyway ·
springdoc-openapi (Swagger UI) · JUnit 5 + Mockito + AssertJ · Maven

## Como executar

**Pré-requisitos:** JDK 21, Maven 3.9+ (ou o IntelliJ IDEA, que já traz o Maven) e PostgreSQL 16
(direto na máquina ou via Docker).

1. Suba o banco. Com Docker:
   ```bash
   docker compose up -d
   ```
   Sem Docker: crie um banco `william_modas` no seu PostgreSQL local (usuário/senha `postgres`).
   Se o seu usuário ou senha forem outros, defina as variáveis `DB_URL`, `DB_USER` e `DB_PASSWORD`.

2. Rode a aplicação:
   ```bash
   mvn spring-boot:run
   ```
   Na primeira execução, o Flyway cria as tabelas e carrega **dados fictícios de demonstração**
   (5 produtos, 14 variações e o histórico de movimentações).

3. Acesse a documentação interativa: **http://localhost:8080/swagger-ui.html**

4. (Opcional) Importe `docs/william-modas.postman_collection.json` no Postman ou no Insomnia. É o
   roteiro da demonstração, com casos de sucesso e de erro.

> Para usar com dados reais da loja, remova `classpath:db/exemplo` de `spring.flyway.locations`
> no `application.yml` **antes** da primeira execução.

## Testes

```bash
mvn test
```

Os testes ficam em `src/test`: domínio (regras de saldo, SKU, margem, estratégias), casos de uso
(com Mockito) e a camada web (`@WebMvcTest`: status 201/400/422 e formato do erro).

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| GET/POST | `/api/categorias` | Lista / cadastra categorias |
| GET/PUT/DELETE | `/api/categorias/{id}` | Consulta / renomeia / exclui |
| GET/POST | `/api/fornecedores` | Lista / cadastra fornecedores |
| GET/PUT/DELETE | `/api/fornecedores/{id}` | Consulta / atualiza / exclui |
| GET | `/api/produtos?categoriaId=&nome=` | Lista produtos com filtros |
| POST | `/api/produtos` | Cadastra produto |
| GET/PUT | `/api/produtos/{id}` | Detalha (com grade e total em estoque) / atualiza |
| PATCH | `/api/produtos/{id}/desativar` · `/reativar` | Tira de linha / volta |
| GET/POST | `/api/produtos/{id}/variacoes` | Lista / adiciona variação (gera o SKU) |
| GET | `/api/variacoes/{id}` · `/api/variacoes/sku/{sku}` | Consulta saldo |
| PATCH | `/api/variacoes/{id}/estoque-minimo` | Altera o estoque mínimo |
| GET | `/api/variacoes/{id}/movimentacoes` | Histórico da variação |
| POST | `/api/movimentacoes` | Registra movimentação |
| GET | `/api/movimentacoes?inicio=AAAA-MM-DD&fim=AAAA-MM-DD` | Movimentações do período |
| GET | `/api/relatorios/estoque-baixo` | O que repor e quanto |
| GET | `/api/relatorios/valor-estoque` | Valor a custo e a preço de venda, por categoria |
| GET | `/api/relatorios/produtos-parados?dias=30` | Peças sem venda no período |

Exemplo — registrar uma venda:

```http
POST /api/movimentacoes
Content-Type: application/json

{ "variacaoId": 1, "tipo": "SAIDA_VENDA", "quantidade": 1, "responsavel": "Maria" }
```

Erros seguem o padrão Problem Details (RFC 7807):

```json
{
  "type": "about:blank",
  "title": "Regra de negócio violada",
  "status": 422,
  "detail": "Estoque insuficiente para o SKU WM3-M-FLORAL: saldo 0, solicitado 1.",
  "instance": "/api/movimentacoes"
}
```

## Estrutura do código

```
src/main/java/br/com/williammodas/estoque
├── domain            # regras de negócio — Java puro, sem Spring
│   ├── model         # Produto, Variacao, Movimentacao, Categoria, Fornecedor
│   ├── movimentacao  # Strategy: RegraDeMovimentacao, Regras, CatalogoDeRegras
│   ├── repository    # portas (interfaces) de persistência
│   ├── event         # EstoqueBaixoEvent
│   └── exception
├── application       # casos de uso (services), comandos, consultas e portas
├── web               # controllers REST, DTOs, tratador de erros
└── infrastructure    # JPA/PostgreSQL, transação, eventos, configuração
```

## Diagramas UML

Os fontes (Mermaid) e as imagens ficam em [`docs/uml`](docs/uml).

**Casos de uso**

![Casos de uso](docs/uml/01-casos-de-uso.png)

**Classes do domínio**

![Classes](docs/uml/02-classes-dominio.png)

**Sequência — registrar venda**

![Sequência](docs/uml/03-sequencia-registrar-venda.png)

**Arquitetura em camadas**

![Arquitetura](docs/uml/04-arquitetura.png)

**Modelo de dados**

![Modelo de dados](docs/uml/05-modelo-dados.png)

## Próximos passos

- Autenticação com perfis (gerente × vendedor).
- Integração com o sistema de vendas atual, para dar baixa automática.
- Envio do alerta de estoque baixo por WhatsApp ou e-mail (basta um novo ouvinte do evento).
- Front-end simples ou app para consultar o saldo pelo SKU da etiqueta.

## Equipe

| Nome | Matrícula |
|---|---|
| Francisco Nogueira de Lima Júnior | 2023010460 |
| Derick de Oliveira Paiva | 2023010543 |
| Ruan Pablo Saraiva Ripardo | 2022010168 |
| Wheverson de Abreu Lima | 2023010523 |
| Felipe Mesquita Pinto | 2023010541 |

Professor orientador: Bruno da Silva Pinho
