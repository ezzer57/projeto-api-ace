# Requisitos — API de Estoque da William Modas

## 1. Contexto

A William Modas é uma loja de roupas de pequeno porte, de gestão familiar. Ela já usa um sistema
básico de vendas, mas o controle de estoque é limitado: não há grade por tamanho/cor com saldo
próprio, não há histórico de quem movimentou o quê e por quê, e a reposição é decidida "no olho".
Consequências típicas: peça vendida que não existe mais na prateleira, tamanho que falta sem
ninguém perceber, dinheiro parado em peças que não giram, perdas (defeito, avaria, furto) que
nunca são registradas.

## 2. Objetivo do MVP

Disponibilizar uma API RESTful que controle o estoque por variação (tamanho + cor), registre
toda movimentação com rastreabilidade e gere relatórios simples de apoio à decisão de compra.
A API complementa o sistema de vendas existente — não o substitui.

## 3. Atores

| Ator | Descrição |
|---|---|
| Gerente/Proprietário | Cadastra produtos, fornecedores e categorias; define estoque mínimo; consulta relatórios; faz ajuste de inventário. |
| Vendedor(a) | Registra saídas por venda e devoluções de clientes; consulta saldo por SKU. |
| Sistema de vendas (futuro) | Poderá consumir a API para dar baixa automática nas vendas. |

## 4. Requisitos funcionais

| ID | Requisito |
|---|---|
| RF01 | Cadastrar, listar, alterar e excluir **categorias** (ex.: Camisas, Calças, Vestidos). |
| RF02 | Cadastrar, listar, alterar e excluir **fornecedores**. |
| RF03 | Cadastrar, listar (filtro por categoria e nome), consultar, alterar e desativar **produtos**, com preço de custo e de venda. |
| RF04 | Cadastrar **variações** de um produto (tamanho + cor), cada uma com SKU gerado automaticamente, saldo próprio e estoque mínimo. |
| RF05 | Consultar uma variação por ID ou por **SKU**. |
| RF06 | Registrar **movimentações**: entrada por compra, saída por venda, devolução de cliente, saída por perda e ajuste de inventário. |
| RF07 | Consultar o **histórico** de movimentações de uma variação e por período. |
| RF08 | Emitir relatório de **estoque baixo** com sugestão de reposição. |
| RF09 | Emitir relatório de **valor em estoque** (a custo e a preço de venda), total e por categoria. |
| RF10 | Emitir relatório de **produtos parados** (com saldo e sem venda há N dias). |
| RF11 | Emitir **alerta** quando uma movimentação deixar a variação com estoque baixo. |

## 5. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Não é permitida saída (venda ou perda) maior que o saldo da variação. |
| RN02 | Saída por perda e ajuste de inventário exigem **motivo**. |
| RN03 | Ajuste de inventário define o saldo para a quantidade contada (pode ser zero). Demais movimentos exigem quantidade maior que zero. |
| RN04 | Toda movimentação guarda saldo anterior, saldo posterior, data/hora e responsável. Movimentações não são editadas nem excluídas. |
| RN05 | Não pode existir duas variações com o mesmo tamanho e cor no mesmo produto. |
| RN06 | Uma variação está com estoque baixo quando saldo ≤ estoque mínimo. A sugestão de reposição completa até 2× o estoque mínimo. |
| RN07 | Preço de venda deve ser maior que zero; preço de custo não pode ser negativo. |
| RN08 | Produto desativado não recebe novas variações. |
| RN09 | Não é possível excluir categoria ou fornecedor que tenha produtos vinculados. |

## 6. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF01 | API REST com JSON, Java 21 e Spring Boot 3. |
| RNF02 | Persistência em PostgreSQL com versionamento de esquema (Flyway). |
| RNF03 | Arquitetura em camadas no estilo Clean Architecture: domínio sem dependência de framework. |
| RNF04 | Erros padronizados no formato Problem Details (RFC 7807) com mensagens em português. |
| RNF05 | Documentação interativa dos endpoints com OpenAPI/Swagger UI. |
| RNF06 | Movimentações concorrentes na mesma variação não podem gerar saldo inconsistente (bloqueio pessimista). |
| RNF07 | Testes unitários de domínio, casos de uso e controller. |

## 7. Fora do escopo do MVP

Autenticação/perfis de acesso, integração automática com o sistema de vendas atual, emissão
fiscal, interface gráfica (front-end) e multiloja. Ficam como evolução.
