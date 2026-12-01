-- Dados FICTÍCIOS para demonstração da API (pitch e validação com a loja).
-- Para usar com dados reais, remova "classpath:db/exemplo" de spring.flyway.locations
-- ANTES da primeira execução.

INSERT INTO categoria (id, nome) VALUES
    (1, 'Camisas'),
    (2, 'Calças'),
    (3, 'Vestidos'),
    (4, 'Bermudas'),
    (5, 'Acessórios');

INSERT INTO fornecedor (id, nome, cnpj, telefone, email) VALUES
    (1, 'Confecções Exemplo Ltda', '11222333000181', '(88) 99999-0001', 'vendas@exemplo.com.br'),
    (2, 'Jeans Modelo Indústria', NULL, '(85) 99999-0002', NULL);

INSERT INTO produto (id, nome, descricao, categoria_id, fornecedor_id, preco_custo, preco_venda, ativo) VALUES
    (1, 'Camisa Polo Piquet', 'Polo masculina 100% algodão', 1, 1, 45.00, 89.90, TRUE),
    (2, 'Calça Jeans Skinny Feminina', 'Cintura alta, lavagem média', 2, 2, 70.00, 149.90, TRUE),
    (3, 'Vestido Midi Floral', 'Viscose, alça fina', 3, 1, 60.00, 139.90, TRUE),
    (4, 'Bermuda Sarja Masculina', 'Sarja com elastano', 4, 1, 40.00, 79.90, TRUE),
    (5, 'Cinto de Couro', 'Fivela niquelada', 5, NULL, 25.00, 59.90, TRUE);

INSERT INTO variacao (id, produto_id, sku, tamanho, cor, quantidade, estoque_minimo) VALUES
    (1,  1, 'WM1-P-AZULMARINHO', 'P',  'Azul Marinho', 3,  3),
    (2,  1, 'WM1-M-AZULMARINHO', 'M',  'Azul Marinho', 8,  3),
    (3,  1, 'WM1-G-AZULMARINHO', 'G',  'Azul Marinho', 2,  3),
    (4,  1, 'WM1-M-BRANCA',      'M',  'Branca',       7,  3),
    (5,  2, 'WM2-36-AZUL',       '36', 'Azul',         1,  2),
    (6,  2, 'WM2-38-AZUL',       '38', 'Azul',         4,  2),
    (7,  2, 'WM2-40-AZUL',       '40', 'Azul',         6,  2),
    (8,  2, 'WM2-42-AZUL',       '42', 'Azul',         5,  2),
    (9,  3, 'WM3-P-FLORAL',      'P',  'Floral',       3,  1),
    (10, 3, 'WM3-M-FLORAL',      'M',  'Floral',       0,  1),
    (11, 3, 'WM3-G-FLORAL',      'G',  'Floral',       4,  1),
    (12, 4, 'WM4-40-BEGE',       '40', 'Bege',         6,  2),
    (13, 4, 'WM4-42-BEGE',       '42', 'Bege',         5,  2),
    (14, 5, 'WM5-U-PRETO',       'U',  'Preto',        10, 4);

-- Entradas há 45 dias (saldo 0 -> quantidade comprada)
INSERT INTO movimentacao (variacao_id, tipo, quantidade, saldo_anterior, saldo_posterior, motivo, responsavel, data_hora) VALUES
    (1,  'ENTRADA_COMPRA', 10, 0, 10, 'NF 1001', 'Gerência', NOW() - INTERVAL '45 days'),
    (2,  'ENTRADA_COMPRA', 12, 0, 12, 'NF 1001', 'Gerência', NOW() - INTERVAL '45 days'),
    (3,  'ENTRADA_COMPRA', 8,  0, 8,  'NF 1001', 'Gerência', NOW() - INTERVAL '45 days'),
    (4,  'ENTRADA_COMPRA', 10, 0, 10, 'NF 1001', 'Gerência', NOW() - INTERVAL '45 days'),
    (5,  'ENTRADA_COMPRA', 6,  0, 6,  'NF 2040', 'Gerência', NOW() - INTERVAL '45 days'),
    (6,  'ENTRADA_COMPRA', 8,  0, 8,  'NF 2040', 'Gerência', NOW() - INTERVAL '45 days'),
    (7,  'ENTRADA_COMPRA', 8,  0, 8,  'NF 2040', 'Gerência', NOW() - INTERVAL '45 days'),
    (8,  'ENTRADA_COMPRA', 5,  0, 5,  'NF 2040', 'Gerência', NOW() - INTERVAL '45 days'),
    (9,  'ENTRADA_COMPRA', 5,  0, 5,  'NF 1002', 'Gerência', NOW() - INTERVAL '45 days'),
    (10, 'ENTRADA_COMPRA', 6,  0, 6,  'NF 1002', 'Gerência', NOW() - INTERVAL '45 days'),
    (11, 'ENTRADA_COMPRA', 4,  0, 4,  'NF 1002', 'Gerência', NOW() - INTERVAL '45 days'),
    (12, 'ENTRADA_COMPRA', 6,  0, 6,  'NF 1003', 'Gerência', NOW() - INTERVAL '45 days'),
    (13, 'ENTRADA_COMPRA', 6,  0, 6,  'NF 1003', 'Gerência', NOW() - INTERVAL '45 days'),
    (14, 'ENTRADA_COMPRA', 15, 0, 15, NULL,      'Gerência', NOW() - INTERVAL '45 days');

-- Vendas recentes (variações 8, 11 e 12 ficam sem venda: aparecem em "produtos parados")
INSERT INTO movimentacao (variacao_id, tipo, quantidade, saldo_anterior, saldo_posterior, motivo, responsavel, data_hora) VALUES
    (1,  'SAIDA_VENDA', 7, 10, 3,  NULL, 'Vendedora', NOW() - INTERVAL '5 days'),
    (2,  'SAIDA_VENDA', 4, 12, 8,  NULL, 'Vendedora', NOW() - INTERVAL '5 days'),
    (3,  'SAIDA_VENDA', 6, 8,  2,  NULL, 'Vendedora', NOW() - INTERVAL '4 days'),
    (4,  'SAIDA_VENDA', 2, 10, 8,  NULL, 'Vendedora', NOW() - INTERVAL '4 days'),
    (5,  'SAIDA_VENDA', 5, 6,  1,  NULL, 'Vendedora', NOW() - INTERVAL '3 days'),
    (6,  'SAIDA_VENDA', 4, 8,  4,  NULL, 'Vendedora', NOW() - INTERVAL '3 days'),
    (7,  'SAIDA_VENDA', 2, 8,  6,  NULL, 'Vendedora', NOW() - INTERVAL '3 days'),
    (9,  'SAIDA_VENDA', 2, 5,  3,  NULL, 'Vendedora', NOW() - INTERVAL '2 days'),
    (10, 'SAIDA_VENDA', 6, 6,  0,  NULL, 'Vendedora', NOW() - INTERVAL '2 days'),
    (13, 'SAIDA_VENDA', 1, 6,  5,  NULL, 'Vendedora', NOW() - INTERVAL '2 days'),
    (14, 'SAIDA_VENDA', 5, 15, 10, NULL, 'Vendedora', NOW() - INTERVAL '1 day');

INSERT INTO movimentacao (variacao_id, tipo, quantidade, saldo_anterior, saldo_posterior, motivo, responsavel, data_hora) VALUES
    (4, 'SAIDA_PERDA', 1, 8, 7, 'Mancha no tecido', 'Gerência', NOW() - INTERVAL '1 day');

-- Ajusta as sequências para os próximos cadastros feitos pela API
SELECT setval(pg_get_serial_sequence('categoria', 'id'), (SELECT MAX(id) FROM categoria));
SELECT setval(pg_get_serial_sequence('fornecedor', 'id'), (SELECT MAX(id) FROM fornecedor));
SELECT setval(pg_get_serial_sequence('produto', 'id'), (SELECT MAX(id) FROM produto));
SELECT setval(pg_get_serial_sequence('variacao', 'id'), (SELECT MAX(id) FROM variacao));
