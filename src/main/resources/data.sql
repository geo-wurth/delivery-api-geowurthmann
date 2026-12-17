-- ================================================================
-- DELIVERY TECH API - DADOS DE TESTE
-- Descrição: Dados de exemplo alinhados com o schema.sql
-- ================================================================

-- Inserir clientes (seguindo validações do schema)
INSERT INTO clientes (nome, email, telefone, endereco, cidade, cep, data_criacao, ativo) VALUES
('João Silva Santos', 'joao.silva@email.com', '(11) 99999-1111', 'Rua das Flores, 123, Jardim Paulista - São Paulo/SP', 'São Paulo', '01310-100', NOW(), true),
('Maria Santos Oliveira', 'maria.santos@email.com', '(11) 99999-2222', 'Avenida Brigadeiro Faria Lima, 456, Itaim Bibi - São Paulo/SP', 'São Paulo', '04538-132', NOW(), true),
('Pedro Oliveira Costa', 'pedro.oliveira@email.com', '(11) 99999-3333', 'Rua Oscar Freire, 789, Cerqueira César - São Paulo/SP', 'São Paulo', '01426-001', NOW(), true),
('Ana Paula Ferreira', 'ana.paula@email.com', '(11) 99999-4444', 'Rua Augusta, 321, Consolação - São Paulo/SP', 'São Paulo', '01305-100', NOW(), true),
('Carlos Eduardo Lima', 'carlos.eduardo@email.com', '(11) 99999-5555', 'Avenida Rebouças, 654, Pinheiros - São Paulo/SP', 'São Paulo', '05402-000', NOW(), false);

-- Inserir restaurantes (seguindo validações do schema)
INSERT INTO restaurantes (nome, categoria, endereco, telefone, taxa_entrega, avaliacao, data_criacao, ativo) VALUES
('Pizzaria Bella Napoli', 'Italiana', 'Avenida Paulista, 1000, Bela Vista - São Paulo/SP', '(11) 3333-1111', 5.00, 4.5, NOW(), true),
('Burger House Premium', 'Hamburgueria', 'Rua Augusta, 500, Consolação - São Paulo/SP', '(11) 3333-2222', 3.50, 4.0, NOW(), true),
('Sushi Master Liberdade', 'Japonesa', 'Rua da Liberdade, 200, Liberdade - São Paulo/SP', '(11) 3333-3333', 8.00, 4.8, NOW(), true),
('Cantina Italiana Nonna', 'Italiana', 'Rua Bela Cintra, 150, Cerqueira César - São Paulo/SP', '(11) 3333-4444', 6.00, 4.2, NOW(), true),
('Taco Bell Mexicano', 'Mexicana', 'Avenida Faria Lima, 800, Itaim Bibi - São Paulo/SP', '(11) 3333-5555', 4.50, 3.8, NOW(), false);

-- Inserir produtos (seguindo validações do schema)
INSERT INTO produtos (nome, descricao, preco, categoria, ativo, disponivel, data_criacao, promocao, preco_promocional, tempo_preparo, restaurante_id) VALUES

-- Pizzaria Bella Napoli (ID: 1)
('Pizza Margherita Tradicional', 'Molho de tomate artesanal, mussarela de búfala e manjericão fresco', 35.90, 'Pizza', true, true, NOW(), false, NULL, 25, 1),
('Pizza Calabresa Especial', 'Molho de tomate, mussarela, calabresa artesanal e cebola roxa', 38.90, 'Pizza', true, true, NOW(), true, 32.90, 25, 1),
('Lasanha Bolonhesa da Casa', 'Lasanha tradicional com molho bolonhesa e queijo gratinado', 28.90, 'Massa', true, true, NOW(), false, NULL, 35, 1),
('Refrigerante Coca-Cola 350ml', 'Coca-Cola gelada em lata de 350ml', 5.90, 'Bebida', true, true, NOW(), false, NULL, 0, 1),

-- Burger House Premium (ID: 2)
('X-Burger Clássico', 'Hambúrguer artesanal, queijo cheddar, alface americana e tomate', 18.90, 'Hambúrguer', true, true, NOW(), false, NULL, 15, 2),
('X-Bacon Premium', 'Hambúrguer artesanal, queijo cheddar, bacon crocante, alface e tomate', 22.90, 'Hambúrguer', true, true, NOW(), true, 19.90, 15, 2),
('Batata Frita Crocante', 'Porção generosa de batata frita crocante com tempero especial', 12.90, 'Acompanhamento', true, true, NOW(), false, NULL, 10, 2),
('Milk Shake de Chocolate', 'Milk shake cremoso de chocolate com chantilly', 8.90, 'Bebida', true, true, NOW(), false, NULL, 5, 2),

-- Sushi Master Liberdade (ID: 3)
('Combo Sashimi Variado', '15 peças de sashimi variado: salmão, atum e peixe branco', 45.90, 'Sashimi', true, true, NOW(), false, NULL, 20, 3),
('Hot Roll Salmão Grelhado', '8 peças de hot roll de salmão grelhado com cream cheese', 32.90, 'Hot Roll', true, true, NOW(), false, NULL, 15, 3),
('Temaki de Atum com Cream Cheese', 'Temaki fresquinho de atum com cream cheese e cebolinha', 15.90, 'Temaki', true, true, NOW(), true, 12.90, 10, 3),
('Combo Tradicional 20 peças', 'Mix de sushi e sashimi - 20 peças variadas', 58.90, 'Combo', true, true, NOW(), false, NULL, 25, 3),

-- Cantina Italiana Nonna (ID: 4)
('Risotto de Camarão', 'Risotto cremoso com camarões frescos e ervas finas', 42.90, 'Risotto', true, true, NOW(), false, NULL, 30, 4),
('Fettuccine Alfredo', 'Massa fresca com molho alfredo cremoso e queijo parmesão', 26.90, 'Massa', true, true, NOW(), false, NULL, 20, 4);

-- Inserir pedidos (seguindo validações do schema com cálculos corretos)
INSERT INTO pedidos (numero_pedido, data_pedido, endereco_entrega, subtotal, taxa_entrega, valor_total, valor_desconto, status, forma_pagamento, observacoes, tempo_estimado_entrega, data_criacao, cliente_id, restaurante_id) VALUES

-- Pedido 1: João - Pizzaria Bella Napoli
-- Pizza Margherita (35.90) + Lasanha (28.90) = 64.80 + Taxa (5.00) = 69.80
('PED1234567890', NOW(), 'Rua das Flores, 123, Jardim Paulista - São Paulo/SP', 64.80, 5.00, 69.80, 0.00, 'PENDENTE', 'PIX', 'Sem cebola na pizza, por favor', 45, NOW(), 1, 1),

-- Pedido 2: Maria - Burger House Premium  
-- X-Bacon (19.90 promocional) + X-Burger (18.90) = 38.80 + Taxa (3.50) = 42.30
('PED1234567891', NOW(), 'Avenida Brigadeiro Faria Lima, 456, Itaim Bibi - São Paulo/SP', 38.80, 3.50, 42.30, 0.00, 'CONFIRMADO', 'CARTAO_CREDITO', 'Ponto da carne: bem passado', 25, NOW(), 2, 2),

-- Pedido 3: Pedro - Sushi Master Liberdade (inicialmente como PREPARANDO)
-- Combo Sashimi (45.90) + Hot Roll (32.90) = 78.80 + Taxa (8.00) = 86.80
('PED1234567892', DATEADD('HOUR', -1, NOW()), 'Rua Oscar Freire, 789, Cerqueira César - São Paulo/SP', 78.80, 8.00, 86.80, 0.00, 'PREPARANDO', 'DINHEIRO', 'Wasabi e shoyu à parte', 45, DATEADD('HOUR', -1, NOW()), 3, 3),

-- Pedido 4: Ana - Pizzaria Bella Napoli (com desconto)
-- Pizza Calabresa promocional (32.90) + Refrigerante (5.90) = 38.80 + Taxa (5.00) - Desconto (5.00) = 38.80
('PED1234567893', DATEADD('MINUTE', -30, NOW()), 'Rua Augusta, 321, Consolação - São Paulo/SP', 38.80, 5.00, 38.80, 5.00, 'PREPARANDO', 'VALE_REFEICAO', 'Primeira compra - desconto aplicado', 30, DATEADD('MINUTE', -30, NOW()), 4, 1),

-- Pedido 5: Carlos - Burger House Premium (inicialmente como CONFIRMADO, será cancelado depois)
-- X-Burger (18.90) + Batata (12.90) = 31.80 + Taxa (3.50) = 35.30
('PED1234567894', DATEADD('HOUR', -2, NOW()), 'Avenida Rebouças, 654, Pinheiros - São Paulo/SP', 31.80, 3.50, 35.30, 0.00, 'CONFIRMADO', 'PIX', 'Aguardando preparo', 30, DATEADD('HOUR', -2, NOW()), 5, 2);

-- Atualizar pedido para ENTREGUE (com data_entrega obrigatória)
UPDATE pedidos SET 
    status = 'ENTREGUE',
    data_entrega = DATEADD('MINUTE', -30, NOW())
WHERE numero_pedido = 'PED1234567892';

-- Atualizar pedido para CANCELADO (com data_cancelamento e motivo obrigatórios)
UPDATE pedidos SET 
    status = 'CANCELADO',
    data_cancelamento = DATEADD('MINUTE', -105, NOW()),
    motivo_cancelamento = 'Cliente solicitou cancelamento - mudança de planos'
WHERE numero_pedido = 'PED1234567894';

-- Inserir itens dos pedidos (seguindo validações do schema)
INSERT INTO itens_pedido (quantidade, preco_unitario, subtotal, observacoes, pedido_id, produto_id) VALUES

-- Pedido 1: João - Pizzaria Bella Napoli
(1, 35.90, 35.90, NULL, 1, 1),  -- Pizza Margherita
(1, 28.90, 28.90, 'Sem pimenta', 1, 3),  -- Lasanha

-- Pedido 2: Maria - Burger House Premium
(1, 19.90, 19.90, 'Bacon extra crocante', 2, 6),  -- X-Bacon (preço promocional)
(1, 18.90, 18.90, NULL, 2, 5),  -- X-Burger

-- Pedido 3: Pedro - Sushi Master Liberdade  
(1, 45.90, 45.90, NULL, 3, 9),  -- Combo Sashimi
(1, 32.90, 32.90, 'Molho à parte', 3, 10),  -- Hot Roll

-- Pedido 4: Ana - Pizzaria Bella Napoli
(1, 32.90, 32.90, NULL, 4, 2),  -- Pizza Calabresa (preço promocional)
(1, 5.90, 5.90, 'Bem gelado', 4, 4),  -- Refrigerante

-- Pedido 5: Carlos - Burger House Premium (cancelado)
(1, 18.90, 18.90, NULL, 5, 5),  -- X-Burger
(1, 12.90, 12.90, NULL, 5, 7);  -- Batata Frita

-- ================================================================
-- VERIFICAÇÕES DE INTEGRIDADE (Comentários informativos)
-- ================================================================

/*
VALIDAÇÕES ATENDIDAS NO DATA.SQL:

✅ CLIENTES:
- Nomes com mais de 2 caracteres
- Emails únicos e com formato válido (@..)
- Endereços com mais de 10 caracteres
- Telefones em formato brasileiro
- Campos cidade e cep preenchidos

✅ RESTAURANTES:
- Nomes únicos com mais de 2 caracteres
- Endereços com mais de 10 caracteres
- Taxa de entrega >= 0
- Avaliação entre 0 e 5
- Telefones em formato brasileiro

✅ PRODUTOS:
- Nomes com mais de 2 caracteres
- Preços positivos
- Preços promocionais menores que preço normal (quando em promoção)
- Tempo de preparo >= 0
- Relacionamento correto com restaurantes

✅ PEDIDOS:
- Endereços de entrega com mais de 10 caracteres
- Valores totais >= 0
- Status válidos (PENDENTE, CONFIRMADO, PREPARANDO, ENTREGUE, CANCELADO)
- Formas de pagamento válidas
- Pedidos cancelados têm data_cancelamento e motivo
- Pedidos entregues têm data_entrega
- Cálculos corretos: valor_total = subtotal + taxa_entrega - valor_desconto

✅ ITENS_PEDIDO:
- Quantidades > 0
- Preços unitários > 0
- Subtotais calculados corretamente (quantidade × preço_unitário)
- Relacionamentos corretos com pedidos e produtos

DADOS DE TESTE INCLUEM:
- 5 clientes (1 inativo)
- 5 restaurantes (1 inativo) 
- 14 produtos (2 em promoção)
- 5 pedidos (status variados: pendente, confirmado, preparando, entregue, cancelado)
- 10 itens de pedido
- Cenários realistas com promoções, descontos e cancelamentos
*/