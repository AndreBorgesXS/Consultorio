Vou ajudá-lo a gerar um arquivo SQL para PostgreSQL com a estrutura de dados do sistema. Primeiro, preciso explorar o projeto para identificar todas as entidades e sua estrutura.Vou agora ler todos os arquivos de modelo para entender a estrutura completa do sistema:Vou analisar as entidades do sistema e criar o arquivo SQL para PostgreSQL. Com base nas entidades encontradas, vou criar o script de estrutura completa do banco de dados.

```sql
-- Script de criação do banco de dados para PostgreSQL
-- Sistema de Consultório Médico
-- Criado em: 2025-07-09

-- Criação do banco de dados
CREATE DATABASE consultorio_db;

-- Conectar ao banco de dados
\c consultorio_db;

-- Criação da tabela Usuario
CREATE TABLE usuario (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    nome_completo VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação da tabela Pessoa (classe base)
CREATE TABLE pessoa (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    email VARCHAR(255),
    telefone VARCHAR(20),
    data_nascimento DATE,
    endereco TEXT,
    cidade VARCHAR(100),
    estado VARCHAR(2),
    cep VARCHAR(10),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação da tabela Medico
CREATE TABLE medico (
    id BIGSERIAL PRIMARY KEY,
    pessoa_id BIGINT NOT NULL REFERENCES pessoa(id) ON DELETE CASCADE,
    usuario_id BIGINT REFERENCES usuario(id) ON DELETE SET NULL,
    crm VARCHAR(20) UNIQUE NOT NULL,
    especialidade VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação da tabela Paciente
CREATE TABLE paciente (
    id BIGSERIAL PRIMARY KEY,
    pessoa_id BIGINT NOT NULL REFERENCES pessoa(id) ON DELETE CASCADE,
    usuario_id BIGINT REFERENCES usuario(id) ON DELETE SET NULL,
    numero_cartao_sus VARCHAR(20),
    convenio VARCHAR(100),
    numero_convenio VARCHAR(50),
    observacoes TEXT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação da tabela Agenda
CREATE TABLE agenda (
    id BIGSERIAL PRIMARY KEY,
    medico_id BIGINT NOT NULL REFERENCES medico(id) ON DELETE CASCADE,
    data_hora TIMESTAMP NOT NULL,
    disponivel BOOLEAN NOT NULL DEFAULT TRUE,
    observacoes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação da tabela Consulta
CREATE TABLE consulta (
    id BIGSERIAL PRIMARY KEY,
    paciente_id BIGINT NOT NULL REFERENCES paciente(id) ON DELETE CASCADE,
    medico_id BIGINT NOT NULL REFERENCES medico(id) ON DELETE CASCADE,
    agenda_id BIGINT REFERENCES agenda(id) ON DELETE SET NULL,
    data_hora TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'AGENDADA',
    tipo_consulta VARCHAR(50),
    observacoes TEXT,
    diagnostico TEXT,
    prescricao TEXT,
    valor_consulta DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Criação de índices para otimização
CREATE INDEX idx_usuario_username ON usuario(username);
CREATE INDEX idx_usuario_role ON usuario(role);
CREATE INDEX idx_pessoa_cpf ON pessoa(cpf);
CREATE INDEX idx_pessoa_email ON pessoa(email);
CREATE INDEX idx_medico_crm ON medico(crm);
CREATE INDEX idx_medico_especialidade ON medico(especialidade);
CREATE INDEX idx_paciente_numero_cartao_sus ON paciente(numero_cartao_sus);
CREATE INDEX idx_agenda_medico_data ON agenda(medico_id, data_hora);
CREATE INDEX idx_agenda_disponivel ON agenda(disponivel);
CREATE INDEX idx_consulta_paciente ON consulta(paciente_id);
CREATE INDEX idx_consulta_medico ON consulta(medico_id);
CREATE INDEX idx_consulta_data_hora ON consulta(data_hora);
CREATE INDEX idx_consulta_status ON consulta(status);

-- Criação de triggers para atualização automática do campo updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_usuario_updated_at BEFORE UPDATE ON usuario
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_pessoa_updated_at BEFORE UPDATE ON pessoa
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_medico_updated_at BEFORE UPDATE ON medico
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_paciente_updated_at BEFORE UPDATE ON paciente
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_agenda_updated_at BEFORE UPDATE ON agenda
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_consulta_updated_at BEFORE UPDATE ON consulta
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Inserção de dados iniciais
INSERT INTO usuario (username, password, nome_completo, role) VALUES 
    ('admin', '$2a$10$8ZEj8HZRjQ.9zqLTdXM3YOcGJNRcYLjCN8y2xb8bxPxqEcU8YrP8a', 'Administrador do Sistema', 'ADMIN'),
    ('atendente', '$2a$10$8ZEj8HZRjQ.9zqLTdXM3YOcGJNRcYLjCN8y2xb8bxPxqEcU8YrP8a', 'Atendente Principal', 'ATENDENTE');

-- Comentários sobre as tabelas
COMMENT ON TABLE usuario IS 'Tabela de usuários do sistema com controle de acesso';
COMMENT ON TABLE pessoa IS 'Tabela base para informações pessoais de médicos e pacientes';
COMMENT ON TABLE medico IS 'Tabela específica para médicos com CRM e especialidade';
COMMENT ON TABLE paciente IS 'Tabela específica para pacientes com informações do SUS e convênio';
COMMENT ON TABLE agenda IS 'Tabela para controle de horários disponíveis dos médicos';
COMMENT ON TABLE consulta IS 'Tabela para registro de consultas médicas';

-- Constraints adicionais
ALTER TABLE usuario ADD CONSTRAINT chk_usuario_role CHECK (role IN ('ADMIN', 'MEDICO', 'PACIENTE', 'ATENDENTE', 'USER'));
ALTER TABLE consulta ADD CONSTRAINT chk_consulta_status CHECK (status IN ('AGENDADA', 'CONFIRMADA', 'REALIZADA', 'CANCELADA', 'FALTOU'));
ALTER TABLE pessoa ADD CONSTRAINT chk_pessoa_estado CHECK (LENGTH(estado) = 2);
ALTER TABLE pessoa ADD CONSTRAINT chk_pessoa_cpf CHECK (LENGTH(cpf) >= 11);

-- Fim do script
```


O arquivo SQL foi criado com a estrutura completa do banco de dados PostgreSQL para o sistema de consultório médico. O script inclui:

## **Principais Tabelas:**

1. **`usuario`** - Controle de acesso ao sistema
2. **`pessoa`** - Informações pessoais básicas (classe base)
3. **`medico`** - Dados específicos dos médicos
4. **`paciente`** - Dados específicos dos pacientes
5. **`agenda`** - Controle de horários disponíveis
6. **`consulta`** - Registro de consultas médicas

## **Recursos Implementados:**

- **Relacionamentos** entre tabelas com chaves estrangeiras
- **Índices** para otimização de consultas
- **Triggers** para atualização automática de timestamps
- **Constraints** para validação de dados
- **Comentários** nas tabelas para documentação
- **Dados iniciais** para usuários administrativos

## **Segurança:**

- Senhas com hash bcrypt
- Constraints de validação
- Controle de integridade referencial

O arquivo foi salvo em `architecture/database_schema.sql` conforme solicitado e está pronto para ser executado no PostgreSQL.