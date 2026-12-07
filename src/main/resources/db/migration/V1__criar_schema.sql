CREATE TABLE profissional (
    id UUID NOT NULL,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_profissional PRIMARY KEY (id),
    CONSTRAINT uk_profissional_email UNIQUE (email)
);

CREATE TABLE paciente (
    id UUID NOT NULL,
    profissional_id UUID NOT NULL,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(11) NOT NULL,
    rg VARCHAR(20),
    data_nascimento DATE NOT NULL,
    endereco VARCHAR(255),
    telefone VARCHAR(11) NOT NULL,
    sexo VARCHAR(20) NOT NULL,
    email VARCHAR(150),
    passa_por_medico BOOLEAN NOT NULL,
    detalhes_medico ${texto_longo},
    toma_medicacao BOOLEAN NOT NULL,
    detalhes_medicacao ${texto_longo},
    escolaridade VARCHAR(30) NOT NULL,
    motivo_consulta ${texto_longo},
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    versao INTEGER NOT NULL DEFAULT 0,
    CONSTRAINT pk_paciente PRIMARY KEY (id),
    CONSTRAINT fk_paciente_profissional FOREIGN KEY (profissional_id) REFERENCES profissional (id),
    CONSTRAINT uk_paciente_profissional_cpf UNIQUE (profissional_id, cpf),
    CONSTRAINT ck_paciente_cpf CHECK (LENGTH(cpf) = 11),
    CONSTRAINT ck_paciente_telefone CHECK (LENGTH(telefone) IN (10, 11)),
    CONSTRAINT ck_paciente_sexo CHECK (sexo IN ('FEMININO', 'MASCULINO', 'OUTRO')),
    CONSTRAINT ck_paciente_escolaridade CHECK (escolaridade IN (
        'FUNDAMENTAL_INCOMPLETO',
        'FUNDAMENTAL_COMPLETO',
        'MEDIO_INCOMPLETO',
        'MEDIO_COMPLETO',
        'SUPERIOR_INCOMPLETO',
        'SUPERIOR_COMPLETO',
        'POS_GRADUACAO'
    ))
);

CREATE INDEX idx_paciente_profissional_nome ON paciente (profissional_id, nome);

CREATE TABLE responsavel (
    id UUID NOT NULL,
    paciente_id UUID NOT NULL,
    nome VARCHAR(150) NOT NULL,
    cpf VARCHAR(11) NOT NULL,
    rg VARCHAR(20) NOT NULL,
    data_nascimento DATE NOT NULL,
    endereco VARCHAR(255) NOT NULL,
    telefone VARCHAR(11) NOT NULL,
    sexo VARCHAR(20) NOT NULL,
    email VARCHAR(150) NOT NULL,
    CONSTRAINT pk_responsavel PRIMARY KEY (id),
    CONSTRAINT uk_responsavel_paciente UNIQUE (paciente_id),
    CONSTRAINT fk_responsavel_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id) ON DELETE CASCADE,
    CONSTRAINT ck_responsavel_cpf CHECK (LENGTH(cpf) = 11),
    CONSTRAINT ck_responsavel_telefone CHECK (LENGTH(telefone) IN (10, 11)),
    CONSTRAINT ck_responsavel_sexo CHECK (sexo IN ('FEMININO', 'MASCULINO', 'OUTRO'))
);

CREATE TABLE anotacao (
    id UUID NOT NULL,
    paciente_id UUID NOT NULL,
    texto ${texto_longo} NOT NULL,
    criada_em TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_anotacao PRIMARY KEY (id),
    CONSTRAINT fk_anotacao_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id) ON DELETE CASCADE
);

CREATE INDEX idx_anotacao_paciente_criada_em ON anotacao (paciente_id, criada_em DESC);

CREATE TABLE questionario (
    id UUID NOT NULL,
    paciente_id UUID NOT NULL,
    titulo VARCHAR(150) NOT NULL,
    aplicado_em TIMESTAMP WITH TIME ZONE NOT NULL,
    conteudo ${texto_longo},
    CONSTRAINT pk_questionario PRIMARY KEY (id),
    CONSTRAINT fk_questionario_paciente FOREIGN KEY (paciente_id) REFERENCES paciente (id) ON DELETE CASCADE
);

CREATE INDEX idx_questionario_paciente ON questionario (paciente_id);
