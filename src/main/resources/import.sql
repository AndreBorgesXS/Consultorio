-- Inserindo Pessoas (tabela pai) para Pacientes
INSERT INTO tbpessoa (nome) VALUES ('Maria Silva');
INSERT INTO paciente (id_pessoa, telefone) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'Maria Silva'), '(63) 99999-1111');

INSERT INTO tbpessoa (nome) VALUES ('João Pereira');
INSERT INTO paciente (id_pessoa, telefone) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'João Pereira'), '(63) 99999-2222');

INSERT INTO tbpessoa (nome) VALUES ('Ana Oliveira');
INSERT INTO paciente (id_pessoa, telefone) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'Ana Oliveira'), '(63) 99999-3333');

-- Inserindo Pessoas (tabela pai) para Médicos
INSERT INTO tbpessoa (nome) VALUES ('Dr. Carlos Santos');
INSERT INTO medico (id_pessoa, crm, especialidade) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'Dr. Carlos Santos'), '12345', 'Cardiologista');

INSERT INTO tbpessoa (nome) VALUES ('Dra. Juliana Mendes');
INSERT INTO medico (id_pessoa, crm, especialidade) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'Dra. Juliana Mendes'), '54321', 'Pediatra');

INSERT INTO tbpessoa (nome) VALUES ('Dr. Roberto Alves');
INSERT INTO medico (id_pessoa, crm, especialidade) VALUES ((SELECT id FROM tbpessoa WHERE nome = 'Dr. Roberto Alves'), '98765', 'Dermatologista');

-- Inserindo Consultas (usando os IDs das pessoas como referência)
INSERT INTO consulta (data, valor, observacao, paciente_id, medico_id) VALUES ('2023-06-10T10:00:00', 150.00, 'Consulta de rotina', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-1111'), (SELECT id_pessoa FROM medico WHERE crm = '12345'));
INSERT INTO consulta (data, valor, observacao, paciente_id, medico_id) VALUES ('2023-06-11T14:30:00', 200.00, 'Retorno pós-exames', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-2222'), (SELECT id_pessoa FROM medico WHERE crm = '12345'));
INSERT INTO consulta (data, valor, observacao, paciente_id, medico_id) VALUES ('2023-06-12T09:15:00', 180.00, 'Primeira consulta', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-3333'), (SELECT id_pessoa FROM medico WHERE crm = '54321'));
INSERT INTO consulta (data, valor, observacao, paciente_id, medico_id) VALUES ('2023-06-13T16:45:00', 220.00, 'Avaliação especializada', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-1111'), (SELECT id_pessoa FROM medico WHERE crm = '98765'));
INSERT INTO consulta (data, valor, observacao, paciente_id, medico_id) VALUES ('2023-06-14T11:30:00', 150.00, 'Consulta de acompanhamento', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-2222'), (SELECT id_pessoa FROM medico WHERE crm = '54321'));

-- Inserindo Agendas (agora com paciente_id para agendas agendadas)
INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status, paciente_id) VALUES ('2025-07-01T08:00:00', '2025-07-01T08:30:00', 30, (SELECT id_pessoa FROM medico WHERE crm = '12345'), 'AGENDADO', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-2222'));

-- INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status) VALUES ('2025-07-04T08:00:00', '2025-07-04T08:30:00', 30, 4, 'DISPONIVEL');
INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status) VALUES ('2025-07-04T09:00:00', '2025-07-04T09:30:00', 30, (SELECT id_pessoa FROM medico WHERE crm = '12345'), 'DISPONIVEL');
INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status) VALUES ('2025-07-04T14:00:00', '2025-07-04T14:30:00', 30, (SELECT id_pessoa FROM medico WHERE crm = '54321'), 'DISPONIVEL');
INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status) VALUES ('2025-07-04T10:00:00', '2025-07-04T10:30:00', 30, (SELECT id_pessoa FROM medico WHERE crm = '98765'), 'DISPONIVEL');
-- Agenda já agendada, vinculando paciente_id 1
INSERT INTO agenda (data_hora_inicio, data_hora_fim, duracao_consulta, medico_id, status, paciente_id) VALUES ('2025-07-04T15:00:00', '2025-07-04T15:30:00', 30, (SELECT id_pessoa FROM medico WHERE crm = '12345'), 'AGENDADO', (SELECT id_pessoa FROM paciente WHERE telefone = '(63) 99999-1111'));

-- Inserindo Usuários para autenticação
-- Senha para 'admin': admin123 (criptografada com BCrypt)
INSERT INTO usuario (username, password, nome_completo, role, ativo) VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM5lE2cBFyl2P.L7QTIe', 'Administrador do Sistema', 'ADMIN', true);
-- Senha para 'user': user123 (criptografada com BCrypt)
INSERT INTO usuario (username, password, nome_completo, role, ativo) VALUES ('user', '$2a$10$5OpERmUQ5pOjqjQoTvdJcuO9yQjgJyoFHq0fynKRFa6.rlCgJdJsG', 'Usuário Comum', 'USER', true);
-- Senha para 'medico': medico123 (criptografada com BCrypt)
INSERT INTO usuario (username, password, nome_completo, role, ativo) VALUES ('medico', '$2a$10$8K7bqMQjP5VQjqQoTvdJcuO9yQjgJyoFHq0fynKRFa6.rlCgJdJsG', 'Dr. Carlos Santos', 'USER', true);