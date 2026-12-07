-- Questionários passam a ter duas partes:
--   * questionario: modelo criado pelo profissional (perguntas de texto ou de escolha);
--   * questionario_aplicado: aplicação do modelo a um paciente, com cópia (snapshot) das
--     perguntas e as respostas. Editar ou excluir o modelo não altera o que já foi aplicado.

-- A tabela atual representa questionários aplicados: renomeia e libera os nomes para o modelo.
ALTER TABLE questionario RENAME TO questionario_aplicado;
ALTER TABLE questionario_aplicado RENAME CONSTRAINT pk_questionario TO pk_questionario_aplicado;
ALTER TABLE questionario_aplicado RENAME CONSTRAINT fk_questionario_paciente TO fk_questionario_aplicado_paciente;
ALTER INDEX idx_questionario_paciente RENAME TO idx_questionario_aplicado_paciente;

CREATE TABLE questionario (
    id UUID NOT NULL,
    profissional_id UUID NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    descricao ${texto_longo},
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_questionario PRIMARY KEY (id),
    CONSTRAINT fk_questionario_profissional FOREIGN KEY (profissional_id) REFERENCES profissional (id)
);

CREATE INDEX idx_questionario_profissional_criado_em ON questionario (profissional_id, criado_em DESC);

CREATE TABLE pergunta (
    id UUID NOT NULL,
    questionario_id UUID NOT NULL,
    ordem INTEGER NOT NULL,
    enunciado VARCHAR(500) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    obrigatoria BOOLEAN NOT NULL,
    CONSTRAINT pk_pergunta PRIMARY KEY (id),
    CONSTRAINT fk_pergunta_questionario FOREIGN KEY (questionario_id) REFERENCES questionario (id) ON DELETE CASCADE,
    CONSTRAINT uk_pergunta_questionario_ordem UNIQUE (questionario_id, ordem),
    CONSTRAINT ck_pergunta_tipo CHECK (tipo IN ('TEXTO', 'MULTIPLA_ESCOLHA', 'CAIXAS_SELECAO'))
);

CREATE TABLE pergunta_opcao (
    pergunta_id UUID NOT NULL,
    ordem INTEGER NOT NULL,
    texto VARCHAR(200) NOT NULL,
    CONSTRAINT pk_pergunta_opcao PRIMARY KEY (pergunta_id, ordem),
    CONSTRAINT fk_pergunta_opcao_pergunta FOREIGN KEY (pergunta_id) REFERENCES pergunta (id) ON DELETE CASCADE
);

-- A aplicação guarda o id do modelo só como referência; se o modelo for excluído, o histórico fica.
ALTER TABLE questionario_aplicado ADD COLUMN questionario_id UUID;
ALTER TABLE questionario_aplicado ADD COLUMN descricao ${texto_longo};
ALTER TABLE questionario_aplicado ADD CONSTRAINT fk_questionario_aplicado_modelo
    FOREIGN KEY (questionario_id) REFERENCES questionario (id) ON DELETE SET NULL;
CREATE INDEX idx_questionario_aplicado_modelo ON questionario_aplicado (questionario_id);

CREATE TABLE questionario_aplicado_item (
    id UUID NOT NULL,
    questionario_aplicado_id UUID NOT NULL,
    ordem INTEGER NOT NULL,
    enunciado VARCHAR(500) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    obrigatoria BOOLEAN NOT NULL,
    opcoes ${texto_longo},
    resposta_texto ${texto_longo},
    opcoes_selecionadas ${texto_longo},
    CONSTRAINT pk_questionario_aplicado_item PRIMARY KEY (id),
    CONSTRAINT fk_questionario_aplicado_item_aplicado FOREIGN KEY (questionario_aplicado_id)
        REFERENCES questionario_aplicado (id) ON DELETE CASCADE,
    CONSTRAINT uk_questionario_aplicado_item_ordem UNIQUE (questionario_aplicado_id, ordem),
    CONSTRAINT ck_questionario_aplicado_item_tipo CHECK (tipo IN ('TEXTO', 'MULTIPLA_ESCOLHA', 'CAIXAS_SELECAO'))
);

-- Preserva o texto livre dos questionários antigos como uma única pergunta de texto.
INSERT INTO questionario_aplicado_item
    (id, questionario_aplicado_id, ordem, enunciado, tipo, obrigatoria, resposta_texto)
SELECT gen_random_uuid(), id, 0, 'Conteúdo', 'TEXTO', FALSE, conteudo
  FROM questionario_aplicado
 WHERE conteudo IS NOT NULL AND TRIM(conteudo) <> '';

ALTER TABLE questionario_aplicado DROP COLUMN conteudo;
