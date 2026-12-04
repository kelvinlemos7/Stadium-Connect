-- Referência: o Hibernate cria isso sozinho (ddl-auto=update), mas é o seu modelo.
CREATE TABLE setores (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    setor_pai_id BIGINT,
    CONSTRAINT fk_setor_pai
        FOREIGN KEY (setor_pai_id) REFERENCES setores(id)
);

CREATE TABLE sinal (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    setor_id BIGINT NOT NULL,
    sinal INT NOT NULL,
    medido_em DATETIME NOT NULL,
    CONSTRAINT fk_sinal
        FOREIGN KEY (setor_id) REFERENCES setores(id)
);
