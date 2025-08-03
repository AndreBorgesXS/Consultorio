-- Script de criação do banco de dados para PostgreSQL
-- Sistema de Consultório Médico com relacionamentos JPA
-- Criado em: 2025-07-09
-- Criação do banco de dados
create database consultorio_db;

-- Conectar ao banco de dados
\c consultorio_db;
-- Criação da tabela Usuario
create table usuario (
                         id bigserial primary key,
                         username varchar(50) unique not null,
                         password varchar(255) not null,
                         nome_completo varchar(255) not null,
                         role varchar(20) not null default 'USER',
                         ativo boolean not null default true,
                         created_at timestamp default current_timestamp,
                         updated_at timestamp default current_timestamp
);

-- Criação da tabela Pessoa (classe base com herança JOINED)
create table pessoa (
                        id bigserial primary key,
                        nome varchar(255) not null,
                        cpf varchar(14) unique not null,
                        email varchar(255),
                        telefone varchar(20),
                        data_nascimento date,
                        endereco text,
                        cidade varchar(100),
                        estado varchar(2),
                        cep varchar(10),
                        created_at timestamp default current_timestamp,
                        updated_at timestamp default current_timestamp
);

-- Criação da tabela Medico (herança JOINED - @PrimaryKeyJoinColumn)
create table medico (
                        id_pessoa bigint primary key references pessoa (id) on delete cascade,
                        especialidade varchar(100) not null,
                        crm varchar(20) unique not null,
                        created_at timestamp default current_timestamp,
                        updated_at timestamp default current_timestamp
);

-- Criação da tabela Paciente (herança JOINED - @PrimaryKeyJoinColumn)
create table paciente (
                          id_pessoa bigint primary key references pessoa (id) on delete cascade,
                          usuario_id bigint references usuario (id) on delete set null,
                          telefone varchar(20) not null,
                          created_at timestamp default current_timestamp,
                          updated_at timestamp default current_timestamp
);

-- Criação da tabela Agenda
create table agenda (
                        id bigserial primary key,
                        medico_id bigint not null references medico (id_pessoa) on delete cascade,
                        data_hora timestamp not null,
                        disponivel boolean not null default true,
                        observacoes text,
                        created_at timestamp default current_timestamp,
                        updated_at timestamp default current_timestamp
);

-- Criação da tabela Consulta
create table consulta (
                          id bigserial primary key,
                          paciente_id bigint not null references paciente (id_pessoa) on delete cascade,
                          medico_id bigint not null references medico (id_pessoa) on delete cascade,
                          agenda_id bigint references agenda (id) on delete set null,
                          data_hora timestamp not null,
                          status varchar(20) not null default 'AGENDADA',
                          tipo_consulta varchar(50),
                          observacoes text,
                          diagnostico text,
                          prescricao text,
                          valor_consulta decimal(10, 2),
                          created_at timestamp default current_timestamp,
                          updated_at timestamp default current_timestamp
);

-- Criação de índices para otimização
create index idx_usuario_username on usuario (username);

create index idx_usuario_role on usuario (role);

create index idx_pessoa_cpf on pessoa (cpf);

create index idx_pessoa_email on pessoa (email);

create index idx_medico_crm on medico (crm);

create index idx_medico_especialidade on medico (especialidade);

create index idx_paciente_telefone on paciente (telefone);

create index idx_agenda_medico_data on agenda (medico_id, data_hora);

create index idx_agenda_disponivel on agenda (disponivel);

create index idx_consulta_paciente on consulta (paciente_id);

create index idx_consulta_medico on consulta (medico_id);

create index idx_consulta_data_hora on consulta (data_hora);

create index idx_consulta_status on consulta (status);

-- Criação de triggers para atualização automática do campo updated_at
create
or replace function update_updated_at_column () returns trigger as $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
RETURN NEW;
END;
$$ language 'plpgsql';

-- Triggers para todas as tabelas
create trigger update_usuario_updated_at before
    update on usuario for each row
    execute function update_updated_at_column ();

create trigger update_pessoa_updated_at before
    update on pessoa for each row
    execute function update_updated_at_column ();

create trigger update_medico_updated_at before
    update on medico for each row
    execute function update_updated_at_column ();

create trigger update_paciente_updated_at before
    update on paciente for each row
    execute function update_updated_at_column ();

create trigger update_agenda_updated_at before
    update on agenda for each row
    execute function update_updated_at_column ();

create trigger update_consulta_updated_at before
    update on consulta for each row
    execute function update_updated_at_column ();

-- Inserção de dados iniciais
insert into
    usuario (username, password, nome_completo, role)
values
    (
        'admin',
        '$2a$10$8ZEj8HZRjQ.9zqLTdXM3YOcGJNRcYLjCN8y2xb8bxPxqEcU8YrP8a',
        'Administrador do Sistema',
        'ADMIN'
    ),
    (
        'atendente',
        '$2a$10$8ZEj8HZRjQ.9zqLTdXM3YOcGJNRcYLjCN8y2xb8bxPxqEcU8YrP8a',
        'Atendente Principal',
        'ATENDENTE'
    );

-- Comentários sobre as tabelas e relacionamentos
comment on table usuario is 'Tabela de usuários do sistema com controle de acesso';

comment on table pessoa is 'Tabela base para herança JOINED - informações pessoais compartilhadas';

comment on table medico is 'Tabela de médicos - herança JOINED com pessoa via id_pessoa';

comment on table paciente is 'Tabela de pacientes - herança JOINED com pessoa via id_pessoa';

comment on table agenda is 'Tabela para controle de horários disponíveis dos médicos';

comment on table consulta is 'Tabela para registro de consultas médicas';

-- Comentários sobre relacionamentos
comment on column medico.id_pessoa is 'Chave primária e estrangeira para herança JOINED com pessoa';

comment on column paciente.id_pessoa is 'Chave primária e estrangeira para herança JOINED com pessoa';

comment on column paciente.usuario_id is 'Relacionamento OneToOne com usuario';

comment on column agenda.medico_id is 'Relacionamento ManyToOne com medico';

comment on column consulta.paciente_id is 'Relacionamento ManyToOne com paciente';

comment on column consulta.medico_id is 'Relacionamento ManyToOne com medico';

comment on column consulta.agenda_id is 'Relacionamento ManyToOne opcional com agenda';

-- Constraints adicionais
alter table usuario
    add constraint chk_usuario_role check (
        role in (
                 'ADMIN',
                 'MEDICO',
                 'PACIENTE',
                 'ATENDENTE',
                 'USER'
            )
        );

alter table consulta
    add constraint chk_consulta_status check (
        status in (
                   'AGENDADA',
                   'CONFIRMADA',
                   'REALIZADA',
                   'CANCELADA',
                   'FALTOU'
            )
        );

alter table pessoa
    add constraint chk_pessoa_estado check (length(estado) = 2);

alter table pessoa
    add constraint chk_pessoa_cpf check (length(cpf) >= 11);

alter table medico
    add constraint chk_medico_crm check (crm ~ '^[0-9]{4,6}(-[A-Z]{2})?$');

alter table paciente
    add constraint chk_paciente_telefone check (
        telefone ~ '^\\([0-9]{2}\\)\\s[0-9]{4,5}-[0-9]{4}$'
    );

-- Views úteis para consultas com herança
create view view_medico_completo as
select
    m.id_pessoa,
    p.nome,
    p.cpf,
    p.email,
    p.telefone,
    p.data_nascimento,
    p.endereco,
    p.cidade,
    p.estado,
    p.cep,
    m.especialidade,
    m.crm
from
    medico m
        join pessoa p on m.id_pessoa = p.id;

create view view_paciente_completo as
select
    pac.id_pessoa,
    p.nome,
    p.cpf,
    p.email,
    p.telefone,
    p.data_nascimento,
    p.endereco,
    p.cidade,
    p.estado,
    p.cep,
    pac.telefone as telefone_contato,
    u.username,
    u.nome_completo
from
    paciente pac
        join pessoa p on pac.id_pessoa = p.id
        left join usuario u on pac.usuario_id = u.id;

-- Função para inserir médico (facilita a herança)
create
or replace function inserir_medico (
  p_nome varchar(255),
  p_cpf varchar(14),
  p_email varchar(255),
  p_telefone varchar(20),
  p_data_nascimento date,
  p_endereco text,
  p_cidade varchar(100),
  p_estado varchar(2),
  p_cep varchar(10),
  p_especialidade varchar(100),
  p_crm varchar(20)
) returns bigint as $$
DECLARE
pessoa_id BIGINT;
BEGIN
    -- Inserir na tabela pessoa
INSERT INTO pessoa (nome, cpf, email, telefone, data_nascimento, endereco, cidade, estado, cep)
VALUES (p_nome, p_cpf, p_email, p_telefone, p_data_nascimento, p_endereco, p_cidade, p_estado, p_cep)
    RETURNING id INTO pessoa_id;

-- Inserir na tabela medico
INSERT INTO medico (id_pessoa, especialidade, crm)
VALUES (pessoa_id, p_especialidade, p_crm);

RETURN pessoa_id;
END;
$$ language plpgsql;

-- Função para inserir paciente (facilita a herança)
create
or replace function inserir_paciente (
  p_nome varchar(255),
  p_cpf varchar(14),
  p_email varchar(255),
  p_telefone varchar(20),
  p_data_nascimento date,
  p_endereco text,
  p_cidade varchar(100),
  p_estado varchar(2),
  p_cep varchar(10),
  p_telefone_contato varchar(20),
  p_usuario_id bigint default null
) returns bigint as $$
DECLARE
pessoa_id BIGINT;
BEGIN
    -- Inserir na tabela pessoa
INSERT INTO pessoa (nome, cpf, email, telefone, data_nascimento, endereco, cidade, estado, cep)
VALUES (p_nome, p_cpf, p_email, p_telefone, p_data_nascimento, p_endereco, p_cidade, p_estado, p_cep)
    RETURNING id INTO pessoa_id;

-- Inserir na tabela paciente
INSERT INTO paciente (id_pessoa, telefone, usuario_id)
VALUES (pessoa_id, p_telefone_contato, p_usuario_id);

RETURN pessoa_id;
END;
$$ language plpgsql;

-- Fim do script