-- =====================================================================
-- Little Summit -- Massa de dados inicial (Impressão 3D)
-- =====================================================================
USE little_summit;

SET @admin_id = (SELECT id FROM users WHERE username = 'admin');

-- ---------------------------------------------------------------------
-- 1. Limpeza (ordem: das tabelas filhas para as tabelas pais)
-- ---------------------------------------------------------------------
SET SQL_SAFE_UPDATES = 0;

DELETE FROM history;
DELETE FROM stock_movements;
DELETE FROM production_orders;
DELETE FROM product_materials;
DELETE FROM products;
DELETE FROM materials;

ALTER TABLE history           AUTO_INCREMENT = 1;
ALTER TABLE stock_movements   AUTO_INCREMENT = 1;
ALTER TABLE production_orders AUTO_INCREMENT = 1;
ALTER TABLE products          AUTO_INCREMENT = 1;
ALTER TABLE materials         AUTO_INCREMENT = 1;

SET SQL_SAFE_UPDATES = 1;

-- ---------------------------------------------------------------------
-- 2. Insumos de Impressão 3D (10) -> ids 1 a 10
-- ---------------------------------------------------------------------
-- Resina UV Standard Cinza já começa ABAIXO do mínimo (350 < 500) para
-- o Dashboard exibir o alerta vermelho logo na abertura da apresentação.
INSERT INTO materials (name, unit, current_quantity, minimum_quantity) VALUES
                                                                           ('Filamento PLA Branco',          'g',  2500.00, 500.00),  -- id 1
                                                                           ('Filamento PLA Preto',           'g',  1800.00, 500.00),  -- id 2
                                                                           ('Filamento PETG Cinza',          'g',  1200.00, 400.00),  -- id 3
                                                                           ('Resina UV Standard Cinza',      'ml',  350.00, 500.00),  -- id 4 (estoque crítico)
                                                                           ('Álcool Isopropílico 99%',       'ml', 1500.00, 400.00),  -- id 5
                                                                           ('Bico Extrusor 0.4mm Latão',     'un',   12.00,   4.00),  -- id 6
                                                                           ('Argola Metálica para Chaveiro', 'un',  150.00,  30.00),  -- id 7
                                                                           ('Ímã de Neodímio 8x3mm',         'un',   80.00,  20.00),  -- id 8
                                                                           ('Caixa Kraft Personalizada',     'un',   45.00,  15.00),  -- id 9
                                                                           ('Plástico Bolha Protetor',       'm',    30.00,  10.00);  -- id 10

-- ---------------------------------------------------------------------
-- 3. Produtos Finais (4) -> ids 1 a 4
-- ---------------------------------------------------------------------
INSERT INTO products (name, description) VALUES
                                             ('Dragão Articulado Print-in-Place',   'Modelo articulado impresso em PLA sem montagem'),          -- id 1
                                             ('Miniatura RPG Colecionável 75mm',    'Miniatura de alta definição em resina UV lavada'),         -- id 2
                                             ('Chaveiro Personalizado Logo 3D',     'Chaveiro bicolor em PLA com argola metálica reforçada'),   -- id 3
                                             ('Suporte Técnico de Headset',         'Suporte estrutural em PETG com base magnética');           -- id 4

-- ---------------------------------------------------------------------
-- 4. Receitas (product_id, material_id, quantidade por unidade)
-- ---------------------------------------------------------------------
INSERT INTO product_materials (product_id, material_id, quantity_per_unit) VALUES
-- Dragão Articulado Print-in-Place
(1, 2, 180.00),   -- 180 g de Filamento PLA Preto
(1, 9,   1.00),   -- 1 Caixa Kraft Personalizada
(1, 10,  0.50),   -- 0,50 m de Plástico Bolha
-- Miniatura RPG Colecionável 75mm
(2, 4,  45.00),   -- 45 ml de Resina UV Standard Cinza
(2, 5,  60.00),   -- 60 ml de Álcool Isopropílico
(2, 9,   1.00),   -- 1 Caixa Kraft Personalizada
-- Chaveiro Personalizado Logo 3D
(3, 1,  15.00),   -- 15 g de Filamento PLA Branco
(3, 2,  10.00),   -- 10 g de Filamento PLA Preto
(3, 7,   1.00),   -- 1 Argola Metálica para Chaveiro
-- Suporte Técnico de Headset
(4, 3, 220.00),   -- 220 g de Filamento PETG Cinza
(4, 8,   4.00),   -- 4 Ímãs de Neodímio
(4, 10,  0.40);   -- 0,40 m de Plástico Bolha

-- ---------------------------------------------------------------------
-- 5. Movimentações iniciais de estoque (soma igual ao saldo atual)
-- ---------------------------------------------------------------------
INSERT INTO stock_movements (material_id, user_id, type, quantity, notes, occurred_at) VALUES
                                                                                           (1,  @admin_id, 'IN', 1500.00, 'Estoque inicial - bobinas PLA Branco',   '2026-11-02 08:00:00'),
                                                                                           (1,  @admin_id, 'IN', 1000.00, 'Compra - reposição filamento branco',    '2026-11-09 10:30:00'),
                                                                                           (2,  @admin_id, 'IN', 1800.00, 'Estoque inicial - bobinas PLA Preto',    '2026-11-02 08:00:00'),
                                                                                           (3,  @admin_id, 'IN', 1200.00, 'Estoque inicial - filamento PETG',       '2026-11-02 08:00:00'),
                                                                                           (4,  @admin_id, 'IN',  350.00, 'Estoque inicial - resina UV cinza',      '2026-11-02 08:00:00'),
                                                                                           (5,  @admin_id, 'IN', 1000.00, 'Estoque inicial - álcool isopropílico',  '2026-11-02 08:00:00'),
                                                                                           (5,  @admin_id, 'IN',  500.00, 'Compra - galão complementar álcool',     '2026-11-10 14:00:00'),
                                                                                           (6,  @admin_id, 'IN',   12.00, 'Estoque inicial - bicos 0.4mm',          '2026-11-02 08:00:00'),
                                                                                           (7,  @admin_id, 'IN',  150.00, 'Estoque inicial - argolas chaveiro',     '2026-11-02 08:00:00'),
                                                                                           (8,  @admin_id, 'IN',   80.00, 'Estoque inicial - ímãs neodímio',        '2026-11-02 08:00:00'),
                                                                                           (9,  @admin_id, 'IN',   45.00, 'Estoque inicial - caixas kraft',         '2026-11-02 08:00:00'),
                                                                                           (10, @admin_id, 'IN',   30.00, 'Estoque inicial - plástico bolha',       '2026-11-02 08:00:00');

-- ---------------------------------------------------------------------
-- 6. Registro no histórico de auditoria
-- ---------------------------------------------------------------------
INSERT INTO history (user_id, action, entity, entity_id, description) VALUES
    (@admin_id, 'CREATE', 'MATERIAL', NULL, 'Carga inicial de insumos e produtos de impressão 3D (seed.sql)');

-- ---------------------------------------------------------------------
-- 7. Conferência rápida: deve listar 10, 4, 12, 12 e 1
-- ---------------------------------------------------------------------
SELECT
    (SELECT COUNT(*) FROM materials)         AS insumos,
    (SELECT COUNT(*) FROM products)          AS produtos,
    (SELECT COUNT(*) FROM product_materials) AS itens_de_receita,
    (SELECT COUNT(*) FROM stock_movements)   AS movimentacoes,
    (SELECT COUNT(*) FROM history)           AS historico;