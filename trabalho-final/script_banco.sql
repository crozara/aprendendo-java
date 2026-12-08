CREATE TABLE animal (
	codigo BIGSERIAL PRIMARY KEY,
	nome VARCHAR(100) NOT NULL,
	nome_tutor VARCHAR(120) NOT NULL,
	cpf_tutor VARCHAR(14) NOT NULL,
	contato_tutor VARCHAR(30) NOT NULL,
	especie_porte VARCHAR(30) NOT NULL, -- FELINO, CANINO_PEQUENO, CANINO_GRANDE, SILVESTRE
	situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE baia (
	codigo BIGSERIAL PRIMARY KEY,
	identificacao VARCHAR(30) NOT NULL UNIQUE,
	tipo VARCHAR(30) NOT NULL, -- COMUM, ISOLAMENTO, UTI
	ocupada BOOLEAN NOT NULL DEFAULT FALSE,
	situacao VARCHAR(20) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE internacao (
	codigo BIGSERIAL PRIMARY KEY,
	cod_animal BIGINT NOT NULL REFERENCES animal(codigo),
	cod_baia BIGINT NOT NULL REFERENCES baia(codigo),
	veterinario_responsavel VARCHAR(120) NOT NULL,
	data_entrada DATE NOT NULL,
	hora_entrada TIME NOT NULL,
	data_saida DATE,
	hora_saida TIME,
	status VARCHAR(20) NOT NULL DEFAULT 'ATIVA', -- ATIVA, ALTA_MEDICA, OBITO
	valor_total_faturado NUMERIC(10, 2) DEFAULT 0.00
);

CREATE TABLE procedimento_realizado (
	codigo BIGSERIAL PRIMARY KEY,
	cod_internacao BIGINT NOT NULL REFERENCES internacao(codigo),
	tipo VARCHAR(30) NOT NULL, -- MEDICACAO, EXAME_IMAGEM, CIRURGIA
	descricao VARCHAR(200) NOT NULL,
	data_hora TIMESTAMP NOT NULL,
	valor_base NUMERIC(10, 2) NOT NULL
);

-- Inserindo 04 animais:

INSERT INTO animal(nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) 
VALUES ('Estrobilobaldo', 'Rafael Orbolato', '123.456.789-10', '(34) 97740-3709', 'CANINO_PEQUENO', 'ATIVO');

INSERT INTO animal(nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) 
VALUES ('Grosbilda', 'Rafael Orbolato', '109.876.543-21', '(34) 94460-8103', 'CANINO_GRANDE', 'ATIVO');

INSERT INTO animal(nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) 
VALUES ('Pipoca', 'Miguel', '579.436.653-21', '(34) 98830-8105', 'FELINO', 'ATIVO');

INSERT INTO animal(nome, nome_tutor, cpf_tutor, contato_tutor, especie_porte, situacao) 
VALUES ('Ararinha', 'Lívia', '979.216.783-21', '(34) 98923-8603', 'SILVESTRE', 'ATIVO');

-- Inserindo 04 baias:

INSERT INTO baia(identificacao, tipo, ocupada)
VALUES ('UTI-01', 'UTI', TRUE);

INSERT INTO baia(identificacao, tipo)
VALUES ('ISO-01', 'ISOLAMENTO');

INSERT INTO baia(identificacao, tipo)
VALUES ('COM-01', 'COMUM');

INSERT INTO baia(identificacao, tipo)
VALUES ('UTI-02', 'UTI');

-- Inserindo 02 internações:

INSERT INTO internacao(veterinario_responsavel, cod_animal, cod_baia, data_entrada, hora_entrada, status, valor_total_faturado)
VALUES ('Amanda', 1, 1, '2026-12-01', '13:00:00', 'ATIVA', 1000.00);

INSERT INTO internacao(veterinario_responsavel, cod_animal, cod_baia, data_entrada, hora_entrada, data_saida, hora_saida, status, valor_total_faturado)
VALUES ('Kauê', 2, 2, '2026-12-05', '15:00:00', '2026-12-06', '15:00:00', 'ALTA_MEDICA', 250.00);

