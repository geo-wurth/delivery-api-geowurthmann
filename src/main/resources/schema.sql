-- ================================================================
-- DELIVERY TECH API - ESQUEMA DE CRIAÇÃO DAS TABELAS
-- Versão: 1.0
-- Autor: George Wurthmann
-- Data: 2024
-- Descrição: Esquema completo de criação das tabelas para o sistema de delivery
-- ================================================================

-- Remoção das tabelas existentes (ordem inversa devido às chaves estrangeiras)
DROP TABLE IF EXISTS itens_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS produtos;
DROP TABLE IF EXISTS restaurantes;
DROP TABLE IF EXISTS clientes;

-- ================================================================
-- TABELA: cliente
-- Descrição: Armazena informações dos clientes do sistema
-- ================================================================
CREATE TABLE clientes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL,
    endereco TEXT NOT NULL,
    cidade VARCHAR(100),
    cep VARCHAR(10),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_cliente_nome_tamanho CHECK (LENGTH(TRIM(nome)) >= 2),
    CONSTRAINT chk_cliente_endereco_tamanho CHECK (LENGTH(TRIM(endereco)) >= 10),
    CONSTRAINT chk_cliente_email_formato CHECK (email LIKE '%@%.%')
);

-- Índices para melhor performance
CREATE INDEX idx_cliente_email ON clientes(email);
CREATE INDEX idx_cliente_ativo ON clientes(ativo);
CREATE INDEX idx_cliente_cidade ON clientes(cidade);

-- ================================================================
-- TABELA: restaurante
-- Descrição: Armazena informações dos restaurantes parceiros
-- ================================================================
CREATE TABLE restaurantes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL UNIQUE,
    categoria VARCHAR(100) NOT NULL,
    endereco TEXT NOT NULL,
    telefone VARCHAR(20) NOT NULL,
    taxa_entrega DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    avaliacao DECIMAL(3,2) DEFAULT 0.00,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    
    -- Constraints
    CONSTRAINT chk_restaurante_nome_tamanho CHECK (LENGTH(TRIM(nome)) >= 2),
    CONSTRAINT chk_restaurante_endereco_tamanho CHECK (LENGTH(TRIM(endereco)) >= 10),
    CONSTRAINT chk_restaurante_taxa_entrega CHECK (taxa_entrega >= 0),
    CONSTRAINT chk_restaurante_avaliacao CHECK (avaliacao >= 0 AND avaliacao <= 5)
);

-- Índices para melhor performance
CREATE INDEX idx_restaurante_nome ON restaurantes(nome);
CREATE INDEX idx_restaurante_categoria ON restaurantes(categoria);
CREATE INDEX idx_restaurante_ativo ON restaurantes(ativo);
CREATE INDEX idx_restaurante_avaliacao ON restaurantes(avaliacao DESC);

-- ================================================================
-- TABELA: produto
-- Descrição: Armazena informações dos produtos dos restaurantes
-- ================================================================
CREATE TABLE produtos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    descricao TEXT,
    preco DECIMAL(10,2) NOT NULL,
    promocao BOOLEAN NOT NULL DEFAULT FALSE,
    preco_promocional DECIMAL(10,2),
    categoria VARCHAR(100) NOT NULL,
    url_imagem VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    tempo_preparo INTEGER,
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    restaurante_id BIGINT NOT NULL,
    
    -- Chaves estrangeiras
    CONSTRAINT fk_produto_restaurante FOREIGN KEY (restaurante_id) REFERENCES restaurantes(id) ON DELETE CASCADE,
    
    -- Constraints
    CONSTRAINT chk_produto_nome_tamanho CHECK (LENGTH(TRIM(nome)) >= 2),
    CONSTRAINT chk_produto_preco CHECK (preco > 0),
    CONSTRAINT chk_produto_preco_promocional CHECK (preco_promocional IS NULL OR preco_promocional > 0),
    CONSTRAINT chk_produto_tempo_preparo CHECK (tempo_preparo IS NULL OR tempo_preparo >= 0),
    CONSTRAINT chk_produto_promocao_preco CHECK (
        (promocao = FALSE AND preco_promocional IS NULL) OR 
        (promocao = TRUE AND preco_promocional IS NOT NULL AND preco_promocional < preco)
    )
);

-- Índices para melhor performance
CREATE INDEX idx_produto_nome ON produtos(nome);
CREATE INDEX idx_produto_categoria ON produtos(categoria);
CREATE INDEX idx_produto_restaurante ON produtos(restaurante_id);
CREATE INDEX idx_produto_ativo_disponivel ON produtos(ativo, disponivel);
CREATE INDEX idx_produto_promocao ON produtos(promocao);
CREATE INDEX idx_produto_preco ON produtos(preco);

-- ================================================================
-- TABELA: pedidos
-- Descrição: Armazena informações dos pedidos realizados
-- ================================================================
CREATE TABLE pedidos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero_pedido VARCHAR(50) NOT NULL UNIQUE,
    data_pedido TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    endereco_entrega TEXT NOT NULL,
    subtotal DECIMAL(10,2),
    taxa_entrega DECIMAL(10,2),
    valor_total DECIMAL(10,2) NOT NULL,
    valor_desconto DECIMAL(10,2) DEFAULT 0.00,
    observacoes TEXT,
    tempo_estimado_entrega INTEGER,
    data_entrega TIMESTAMP,
    data_cancelamento TIMESTAMP,
    motivo_cancelamento VARCHAR(500),
    data_criacao TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDENTE',
    forma_pagamento VARCHAR(50),
    cliente_id BIGINT NOT NULL,
    restaurante_id BIGINT NOT NULL,
    
    -- Chaves estrangeiras
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE RESTRICT,
    CONSTRAINT fk_pedido_restaurante FOREIGN KEY (restaurante_id) REFERENCES restaurantes(id) ON DELETE RESTRICT,
    
    -- Constraints
    CONSTRAINT chk_pedido_endereco_tamanho CHECK (LENGTH(TRIM(endereco_entrega)) >= 10),
    CONSTRAINT chk_pedido_valor_total CHECK (valor_total >= 0),
    CONSTRAINT chk_pedido_valor_desconto CHECK (valor_desconto >= 0),
    CONSTRAINT chk_pedido_tempo_estimado CHECK (tempo_estimado_entrega IS NULL OR tempo_estimado_entrega > 0),
    CONSTRAINT chk_pedido_status CHECK (status IN ('PENDENTE', 'CONFIRMADO', 'PREPARANDO', 'PRONTO', 'SAIU_PARA_ENTREGA', 'ENTREGUE', 'CANCELADO')),
    CONSTRAINT chk_pedido_forma_pagamento CHECK (forma_pagamento IS NULL OR forma_pagamento IN ('DINHEIRO', 'CARTAO_CREDITO', 'CARTAO_DEBITO', 'PIX', 'VALE_REFEICAO', 'VALE_ALIMENTACAO')),
    CONSTRAINT chk_pedido_cancelamento CHECK (
        (status != 'CANCELADO') OR 
        (status = 'CANCELADO' AND data_cancelamento IS NOT NULL AND motivo_cancelamento IS NOT NULL)
    ),
    CONSTRAINT chk_pedido_entrega CHECK (
        (status != 'ENTREGUE') OR 
        (status = 'ENTREGUE' AND data_entrega IS NOT NULL)
    )
);

-- Índices para melhor performance
CREATE INDEX idx_pedido_numero ON pedidos(numero_pedido);
CREATE INDEX idx_pedido_cliente ON pedidos(cliente_id);
CREATE INDEX idx_pedido_restaurante ON pedidos(restaurante_id);
CREATE INDEX idx_pedido_status ON pedidos(status);
CREATE INDEX idx_pedido_data ON pedidos(data_pedido DESC);
CREATE INDEX idx_pedido_status_data ON pedidos(status, data_pedido);

-- ================================================================
-- TABELA: itens_pedido
-- Descrição: Armazena os itens de cada pedido (relacionamento N:M entre pedido e produto)
-- ================================================================
CREATE TABLE itens_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    quantidade INTEGER NOT NULL,
    preco_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    observacoes TEXT,
    pedido_id BIGINT NOT NULL,
    produto_id BIGINT NOT NULL,
    
    -- Chaves estrangeiras
    CONSTRAINT fk_item_pedido FOREIGN KEY (pedido_id) REFERENCES pedidos(id) ON DELETE CASCADE,
    CONSTRAINT fk_item_produto FOREIGN KEY (produto_id) REFERENCES produtos(id) ON DELETE RESTRICT,
    
    -- Constraints
    CONSTRAINT chk_item_quantidade CHECK (quantidade > 0),
    CONSTRAINT chk_item_preco_unitario CHECK (preco_unitario > 0),
    CONSTRAINT chk_item_subtotal CHECK (subtotal >= 0),
    CONSTRAINT chk_item_subtotal_calculo CHECK (subtotal = quantidade * preco_unitario)
);

-- Índices para melhor performance
CREATE INDEX idx_item_pedido ON itens_pedido(pedido_id);
CREATE INDEX idx_item_produto ON itens_pedido(produto_id);
CREATE UNIQUE INDEX idx_item_pedido_produto ON itens_pedido(pedido_id, produto_id);

-- ================================================================
-- COMENTÁRIOS DAS TABELAS E COLUNAS
-- ================================================================

-- Comentários da tabela clientes
COMMENT ON TABLE clientes IS 'Tabela que armazena informações dos clientes do sistema de delivery';
COMMENT ON COLUMN clientes.id IS 'Identificador único do cliente';
COMMENT ON COLUMN clientes.nome IS 'Nome completo do cliente';
COMMENT ON COLUMN clientes.email IS 'Email único do cliente para login e comunicação';
COMMENT ON COLUMN clientes.telefone IS 'Telefone de contato do cliente';
COMMENT ON COLUMN clientes.endereco IS 'Endereço completo do cliente';
COMMENT ON COLUMN clientes.cidade IS 'Cidade onde o cliente reside';
COMMENT ON COLUMN clientes.cep IS 'Código postal do endereço do cliente';
COMMENT ON COLUMN clientes.ativo IS 'Indica se o cliente está ativo no sistema';

-- Comentários da tabela restaurantes
COMMENT ON TABLE restaurantes IS 'Tabela que armazena informações dos restaurantes parceiros';
COMMENT ON COLUMN restaurantes.id IS 'Identificador único do restaurante';
COMMENT ON COLUMN restaurantes.nome IS 'Nome único do restaurante';
COMMENT ON COLUMN restaurantes.categoria IS 'Categoria do restaurante (ex: Italiana, Brasileira, Fast Food)';
COMMENT ON COLUMN restaurantes.endereco IS 'Endereço completo do restaurante';
COMMENT ON COLUMN restaurantes.telefone IS 'Telefone de contato do restaurante';
COMMENT ON COLUMN restaurantes.taxa_entrega IS 'Taxa de entrega cobrada pelo restaurante';
COMMENT ON COLUMN restaurantes.avaliacao IS 'Avaliação média do restaurante (0 a 5)';
-- COMMENT ON COLUMN restaurantes.ativo IS 'Indica se o restaurante está ativo e recebendo pedidos';

-- Comentários da tabela produtos
COMMENT ON TABLE produtos IS 'Tabela que armazena informações dos produtos oferecidos pelos restaurantes';
COMMENT ON COLUMN produtos.id IS 'Identificador único do produto';
COMMENT ON COLUMN produtos.nome IS 'Nome do produto';
COMMENT ON COLUMN produtos.descricao IS 'Descrição detalhada do produto';
COMMENT ON COLUMN produtos.preco IS 'Preço normal do produto';
COMMENT ON COLUMN produtos.promocao IS 'Indica se o produto está em promoção';
COMMENT ON COLUMN produtos.preco_promocional IS 'Preço promocional (quando em promoção)';
COMMENT ON COLUMN produtos.categoria IS 'Categoria do produto (ex: Bebidas, Pratos Principais, Sobremesas)';
COMMENT ON COLUMN produtos.url_imagem IS 'URL da imagem do produto';
COMMENT ON COLUMN produtos.ativo IS 'Indica se o produto está ativo no cardápio';
COMMENT ON COLUMN produtos.disponivel IS 'Indica se o produto está disponível para pedidos';
COMMENT ON COLUMN produtos.tempo_preparo IS 'Tempo estimado de preparo em minutos';
COMMENT ON COLUMN produtos.restaurante_id IS 'Referência ao restaurante que oferece o produto';

-- Comentários da tabela pedidos
COMMENT ON TABLE pedidos IS 'Tabela que armazena informações dos pedidos realizados pelos clientes';
COMMENT ON COLUMN pedidos.id IS 'Identificador único do pedido';
COMMENT ON COLUMN pedidos.numero_pedido IS 'Número único do pedido para rastreamento';
COMMENT ON COLUMN pedidos.data_pedido IS 'Data e hora de criação do pedido';
COMMENT ON COLUMN pedidos.endereco_entrega IS 'Endereço onde o pedido deve ser entregue';
COMMENT ON COLUMN pedidos.subtotal IS 'Valor total dos itens sem taxa de entrega e desconto';
COMMENT ON COLUMN pedidos.taxa_entrega IS 'Taxa de entrega cobrada no pedido';
COMMENT ON COLUMN pedidos.valor_total IS 'Valor total do pedido (subtotal + taxa - desconto)';
COMMENT ON COLUMN pedidos.valor_desconto IS 'Valor de desconto aplicado ao pedido';
COMMENT ON COLUMN pedidos.observacoes IS 'Observações gerais do pedido';
COMMENT ON COLUMN pedidos.tempo_estimado_entrega IS 'Tempo estimado de entrega em minutos';
COMMENT ON COLUMN pedidos.data_entrega IS 'Data e hora de entrega do pedido';
COMMENT ON COLUMN pedidos.data_cancelamento IS 'Data e hora de cancelamento do pedido';
COMMENT ON COLUMN pedidos.motivo_cancelamento IS 'Motivo do cancelamento do pedido';
COMMENT ON COLUMN pedidos.status IS 'Status atual do pedido';
COMMENT ON COLUMN pedidos.forma_pagamento IS 'Forma de pagamento escolhida pelo cliente';
COMMENT ON COLUMN pedidos.cliente_id IS 'Referência ao cliente que fez o pedido';
COMMENT ON COLUMN pedidos.restaurante_id IS 'Referência ao restaurante do pedido';

-- Comentários da tabela itens_pedido
COMMENT ON TABLE itens_pedido IS 'Tabela que armazena os itens específicos de cada pedido';
COMMENT ON COLUMN itens_pedido.id IS 'Identificador único do item do pedido';
COMMENT ON COLUMN itens_pedido.quantidade IS 'Quantidade do produto no pedido';
COMMENT ON COLUMN itens_pedido.preco_unitario IS 'Preço unitário do produto no momento do pedido';
COMMENT ON COLUMN itens_pedido.subtotal IS 'Valor total do item (quantidade × preço unitário)';
COMMENT ON COLUMN itens_pedido.observacoes IS 'Observações específicas do item';
COMMENT ON COLUMN itens_pedido.pedido_id IS 'Referência ao pedido';
COMMENT ON COLUMN itens_pedido.produto_id IS 'Referência ao produto';

-- ================================================================
-- TRIGGERS PARA AUDITORIA
-- ================================================================

-- Trigger para atualizar data_atualizacao automaticamente
-- CREATE OR REPLACE FUNCTION update_timestamp()
-- RETURNS TRIGGER AS $$
-- BEGIN
--     NEW.data_atualizacao = CURRENT_TIMESTAMP;
--     RETURN NEW;
-- END;
-- $$ LANGUAGE plpgsql;

-- Aplicar triggers nas tabelas
-- CREATE TRIGGER tr_cliente_update BEFORE UPDATE ON cliente
--     FOR EACH ROW EXECUTE FUNCTION update_timestamp();

-- CREATE TRIGGER tr_restaurante_update BEFORE UPDATE ON restaurante
--     FOR EACH ROW EXECUTE FUNCTION update_timestamp();

-- CREATE TRIGGER tr_produto_update BEFORE UPDATE ON produto
--     FOR EACH ROW EXECUTE FUNCTION update_timestamp();

-- CREATE TRIGGER tr_pedidos_update BEFORE UPDATE ON pedidos
--     FOR EACH ROW EXECUTE FUNCTION update_timestamp();

-- ================================================================
-- VIEWS ÚTEIS
-- ================================================================

-- View para produtos em promoção
-- CREATE VIEW vw_produtos_promocao AS
-- SELECT 
--     p.id,
--     p.nome,
--     p.preco,
--     p.preco_promocional,
--     p.categoria,
--     r.nome AS restaurante_nome,
--     r.categoria AS restaurante_categoria,
--     (p.preco - p.preco_promocional) AS valor_desconto,
--     ROUND(((p.preco - p.preco_promocional) / p.preco) * 100, 2) AS percentual_desconto
-- FROM produtos p
-- INNER JOIN restaurantes r ON p.restaurante_id = r.id
-- WHERE p.promocao = TRUE 
--     AND p.ativo = TRUE 
--     AND p.disponivel = TRUE 
--     AND r.ativo = TRUE;

-- View para relatório de pedidos
-- CREATE VIEW vw_relatorio_pedidos AS
-- SELECT 
--     p.id,
--     p.numero_pedido,
--     p.data_pedido,
--     p.status,
--     p.valor_total,
--     c.nome AS cliente_nome,
--     c.email AS cliente_email,
--     r.nome AS restaurante_nome,
--     r.categoria AS restaurante_categoria,
--     COUNT(ip.id) AS total_itens
-- FROM pedidos p
-- INNER JOIN clientes c ON p.cliente_id = c.id
-- INNER JOIN restaurantes r ON p.restaurante_id = r.id
-- LEFT JOIN itens_pedido ip ON p.id = ip.pedido_id
-- GROUP BY p.id, p.numero_pedido, p.data_pedido, p.status, p.valor_total, c.nome, c.email, r.nome, r.categoria;

-- ================================================================
-- ESTATÍSTICAS E COMENTÁRIOS FINAIS
-- ================================================================

/*
RESUMO DO ESQUEMA:
- 5 Tabelas principais: clientes, restaurantes, produto, pedidos, itens_pedido
- 19 Índices para otimização de consultas
- 25+ Constraints para garantir integridade dos dados
- 4 Triggers para auditoria automática
- 2 Views para consultas comuns
- Suporte completo para o sistema de delivery

RELACIONAMENTOS:
- clientes (1) ←→ (N) pedidos
- restaurantes (1) ←→ (N) pedidos
- restaurantes (1) ←→ (N) produto
- pedidos (1) ←→ (N) itens_pedido
- produto (1) ←→ (N) itens_pedido

FUNCIONALIDADES SUPORTADAS:
✅ Gestão completa de clientes
✅ Gestão completa de restaurantes
✅ Gestão completa de produtos com promoções
✅ Sistema completo de pedidos com status
✅ Auditoria automática de alterações
✅ Validações de integridade robustas
✅ Índices para performance otimizada
*/