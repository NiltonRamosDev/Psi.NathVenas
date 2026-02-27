CREATE TABLE IF NOT EXISTS pacientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    telefone VARCHAR(255) NOT NULL,
    data_nascimento DATE NOT NULL,
    endereco TEXT,
    observacoes TEXT,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0)
);

CREATE TABLE IF NOT EXISTS psicologos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    crp VARCHAR(255) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL,
    telefone VARCHAR(255) NOT NULL,
    especializacao VARCHAR(255),
    formacao TEXT,
    biografia TEXT,
    ativo BOOLEAN,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0)
);

CREATE TABLE IF NOT EXISTS agendamentos (
    id BIGSERIAL PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    psicologo_id BIGINT NOT NULL,
    data_hora TIMESTAMP(6) NOT NULL,
    duracao_minutos INTEGER,
    status VARCHAR(255) NOT NULL,
    observacoes TEXT,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0),
    CONSTRAINT fk_agendamentos_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id),
    CONSTRAINT fk_agendamentos_psicologo FOREIGN KEY (psicologo_id) REFERENCES psicologos (id)
);

CREATE TABLE IF NOT EXISTS sessoes (
    id BIGSERIAL PRIMARY KEY,
    paciente_id BIGINT NOT NULL,
    psicologo_id BIGINT NOT NULL,
    agendamento_id BIGINT,
    data_hora TIMESTAMP(6) NOT NULL,
    duracao_minutos INTEGER,
    anamnese TEXT,
    observacoes TEXT,
    plano_terapeutico TEXT,
    valor_sessao DOUBLE PRECISION,
    pago BOOLEAN,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0),
    CONSTRAINT fk_sessoes_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes (id),
    CONSTRAINT fk_sessoes_psicologo FOREIGN KEY (psicologo_id) REFERENCES psicologos (id),
    CONSTRAINT fk_sessoes_agendamento FOREIGN KEY (agendamento_id) REFERENCES agendamentos (id)
);

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    email_verified_at TIMESTAMP(0),
    password VARCHAR(255) NOT NULL,
    remember_token VARCHAR(255),
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0)
);

CREATE TABLE IF NOT EXISTS roles (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0)
);

CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE INDEX IF NOT EXISTS idx_agendamentos_data_hora ON agendamentos (data_hora);
CREATE INDEX IF NOT EXISTS idx_sessoes_data_hora ON sessoes (data_hora);
CREATE INDEX IF NOT EXISTS idx_sessoes_pago ON sessoes (pago);
