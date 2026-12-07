MERGE INTO controle_trocas (id) KEY (id) VALUES (1);

INSERT INTO categorias (codigo, nome, descricao) VALUES
    ('CASA_E_JARDIM', 'Casa e jardim', 'Utensílios, decoração e itens de jardim.'),
    ('ELETRONICOS', 'Eletrônicos', 'Áudio, informática e acessórios.'),
    ('ESPORTE_E_LAZER', 'Esporte e lazer', 'Equipamentos esportivos, jogos e passatempos.'),
    ('LIVROS', 'Livros', 'Ficção, quadrinhos e material de estudo.'),
    ('MODA_E_ACESSORIOS', 'Moda e acessórios', 'Roupas, calçados e bolsas.');
