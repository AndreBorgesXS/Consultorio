package br.edu.ifto.consultorio.service;

import br.edu.ifto.consultorio.model.Agenda;
import br.edu.ifto.consultorio.model.Agenda.StatusAgenda;
import br.edu.ifto.consultorio.model.Consulta;
import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.repository.AgendaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela lógica de negócio relacionada às agendas.
 * Utiliza o repositório para acessar os dados e implementa regras de negócio adicionais quando necessário.
 */
@Service
public class AgendaService {

    private static final Logger logger = LoggerFactory.getLogger(AgendaService.class);

    private final AgendaRepository agendaRepository;
    private final ConsultaService consultaService;

    @Autowired
    public AgendaService(AgendaRepository agendaRepository, ConsultaService consultaService) {
        this.agendaRepository = agendaRepository;
        this.consultaService = consultaService;
    }

    /**
     * Lista todas as agendas cadastradas.
     * 
     * @return Lista de todas as agendas
     */
    public List<Agenda> listarTodas() {
        return agendaRepository.findAll();
    }
    
    /**
     * Lista todas as agendas disponíveis.
     */
    public List<Agenda> listarDisponiveis() {
        return agendaRepository.findByStatus(StatusAgenda.DISPONIVEL);
    }
    
    /**
     * Lista todas as agendas de um paciente.
     * 
     * @param paciente Paciente para filtrar as agendas
     * @return Lista de agendas do paciente
     */
    public List<Agenda> listarPorPaciente(Paciente paciente) {
        return agendaRepository.findByPaciente(paciente);
    }
    
    /**
     * Lista todas as agendas de um paciente com status AGENDADO.
     * 
     * @param paciente Paciente para filtrar as agendas
     * @return Lista de agendas agendadas do paciente
     */
    public List<Agenda> listarAgendadasPorPaciente(Paciente paciente) {
        return agendaRepository.findByPacienteAndStatus(paciente, StatusAgenda.AGENDADO);
    }

    /**
     * Busca uma agenda pelo seu ID.
     * 
     * @param id ID da agenda a ser buscada
     * @return Optional contendo a agenda, se encontrada
     */
    public Optional<Agenda> buscarPorId(Long id) {
        return agendaRepository.findById(id);
    }

    /**
     * Lista todas as agendas com status DISPONIVEL.
     * 
     * @return Lista de agendas disponíveis
     */
//    public List<Agenda> listarDisponiveis() {
//        return agendaRepository.findByStatus(StatusAgenda.DISPONIVEL);
//    }

    /**
     * Lista todas as agendas de um médico com status DISPONIVEL.
     * 
     * @param medico Médico para filtrar as agendas
     * @return Lista de agendas disponíveis do médico
     */
    public List<Agenda> listarDisponiveisPorMedico(Medico medico) {
        return agendaRepository.findByMedicoAndStatus(medico, StatusAgenda.DISPONIVEL);
    }

    /**
     * Busca agendas disponíveis por data.
     * 
     * @param data Data para buscar agendas disponíveis
     * @return Lista de agendas disponíveis na data especificada
     */
    public List<Agenda> buscarDisponiveisPorData(LocalDate data) {
        return agendaRepository.buscarPorDataEStatus(data, StatusAgenda.DISPONIVEL);
    }

    /**
     * Busca agendas disponíveis em um intervalo de datas.
     * 
     * @param dataInicio Data inicial do intervalo
     * @param dataFim Data final do intervalo
     * @return Lista de agendas disponíveis no intervalo especificado
     */
    public List<Agenda> buscarDisponiveisPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
        return agendaRepository.buscarPorPeriodoEStatus(inicio, fim, StatusAgenda.DISPONIVEL);
    }

    /**
     * Busca agendas disponíveis de um médico em um intervalo de datas.
     * 
     * @param medico Médico para filtrar as agendas
     * @param dataInicio Data inicial do intervalo
     * @param dataFim Data final do intervalo
     * @return Lista de agendas disponíveis do médico no intervalo especificado
     */
    public List<Agenda> buscarDisponiveisPorMedicoEPeriodo(Medico medico, LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
        return agendaRepository.buscarPorMedicoEPeriodoEStatus(medico, inicio, fim, StatusAgenda.DISPONIVEL);
    }
    
    /**
     * Busca agendas disponíveis de um médico em uma data específica.
     * 
     * @param medico Médico para filtrar as agendas
     * @param data Data para buscar agendas disponíveis
     * @return Lista de agendas disponíveis do médico na data especificada
     */
    public List<Agenda> buscarDisponiveisPorMedicoEData(Medico medico, LocalDate data) {
        return buscarDisponiveisPorMedicoEPeriodo(medico, data, data);
    }

    /**
     * Salva ou atualiza uma agenda.
     * Verifica se a data não é um final de semana e se o horário está dentro do período de funcionamento.
     * 
     * @param agenda Agenda a ser salva ou atualizada
     * @return Agenda salva com ID atualizado
     * @throws IllegalArgumentException se a data for um final de semana ou o horário estiver fora do período de funcionamento
     */
    public Agenda salvar(Agenda agenda) {
        // Verifica se a data é um final de semana
        if (Agenda.isFinDeSemana(agenda.getDataHoraInicio().toLocalDate())) {
            throw new IllegalArgumentException("Não é possível agendar em finais de semana");
        }
        
        // Verifica se o horário está dentro do período de funcionamento (8h às 18h)
        if (!Agenda.isDentroHorarioFuncionamento(agenda.getDataHoraInicio().toLocalTime()) ||
            !Agenda.isDentroHorarioFuncionamento(agenda.getDataHoraFim().toLocalTime())) {
            throw new IllegalArgumentException("O horário deve estar entre 08h e 18h");
        }
        
        // Verifica se a duração da consulta é válida (30 ou 60 minutos)
        if (agenda.getDuracaoConsulta() != 30 && agenda.getDuracaoConsulta() != 60) {
            throw new IllegalArgumentException("A duração da consulta deve ser de 30 ou 60 minutos");
        }
        
        return agendaRepository.save(agenda);
    }

    /**
     * Cria múltiplas agendas para um médico em um intervalo de datas e horários.
     * 
     * @param medico Médico para o qual as agendas serão criadas
     * @param dataInicio Data inicial do intervalo
     * @param dataFim Data final do intervalo
     * @param horaInicio Hora de início do expediente
     * @param horaFim Hora de fim do expediente
     * @param duracaoConsulta Duração de cada consulta em minutos (30 ou 60)
     * @return Lista de agendas criadas
     */
    public List<Agenda> criarAgendas(Medico medico, LocalDate dataInicio, LocalDate dataFim, 
                                    LocalTime horaInicio, LocalTime horaFim, Integer duracaoConsulta) {
        List<Agenda> agendasCriadas = new ArrayList<>();
        
        // Verifica se os horários estão dentro do período de funcionamento
        if (!Agenda.isDentroHorarioFuncionamento(horaInicio) || !Agenda.isDentroHorarioFuncionamento(horaFim)) {
            throw new IllegalArgumentException("O horário deve estar entre 08h e 18h");
        }
        
        // Verifica se a duração da consulta é válida
        if (duracaoConsulta != 30 && duracaoConsulta != 60) {
            throw new IllegalArgumentException("A duração da consulta deve ser de 30 ou 60 minutos");
        }
        
        LocalDate dataAtual = dataInicio;
        while (!dataAtual.isAfter(dataFim)) {
            // Pula finais de semana
            if (!Agenda.isFinDeSemana(dataAtual)) {
                LocalTime horaAtual = horaInicio;
                while (horaAtual.plusMinutes(duracaoConsulta).isBefore(horaFim) || 
                       horaAtual.plusMinutes(duracaoConsulta).equals(horaFim)) {
                    LocalDateTime inicio = LocalDateTime.of(dataAtual, horaAtual);
                    LocalDateTime fim = inicio.plusMinutes(duracaoConsulta);
                    
                    Agenda agenda = new Agenda(inicio, fim, duracaoConsulta, medico);
                    agenda.setStatus(StatusAgenda.DISPONIVEL);
                    
                    agendasCriadas.add(salvar(agenda));
                    
                    horaAtual = horaAtual.plusMinutes(duracaoConsulta);
                }
            }
            dataAtual = dataAtual.plusDays(1);
        }
        
        return agendasCriadas;
    }

    /**
     * Agenda uma consulta em uma agenda disponível.
     * 
     * @param agenda Agenda onde a consulta será agendada
     * @param consulta Consulta a ser agendada
     * @return Consulta salva
     * @throws IllegalStateException se a agenda não estiver disponível
     */
//    public void agendarConsulta(Agenda agenda, Consulta consulta) {
//        if (agenda.getStatus() != StatusAgenda.DISPONIVEL && agenda.getStatus() != StatusAgenda.CANCELADO) {
//            throw new IllegalStateException("Esta agenda não está disponível para agendamento");
//        }
//
//        // Define a data da consulta com base na agenda
//        consulta.setData(agenda.getDataHoraInicio());
//
//        // Define o médico da consulta com base na agenda
//        consulta.setMedico(agenda.getMedico());
//
//        // Vincula a consulta à agenda e vice-versa
//        agenda.setStatus(StatusAgenda.AGENDADO);
//        agenda.setConsulta(consulta);
//        consulta.setAgenda(agenda);
//
//        // Salva a agenda atualizada
//        agendaRepository.save(agenda);
//
//    }
    public void agendarConsulta(Agenda agenda, Consulta consulta) {
        if (agenda.getStatus() != StatusAgenda.DISPONIVEL && agenda.getStatus() != StatusAgenda.CANCELADO) {
            throw new IllegalStateException("Esta agenda não está disponível para agendamento");
        }
        agenda.setPaciente(consulta.getPaciente());
        agenda.setValor(consulta.getValor()); // Salva o valor definido no agendamento
        agenda.setStatus(StatusAgenda.AGENDADO);
        agendaRepository.save(agenda);
    }
    
    /**
     * Agenda uma consulta para um paciente.
     * 
     * @param agenda Agenda onde a consulta será agendada
     * @param paciente Paciente que está agendando a consulta
     * @param valor Valor da consulta
     * @return Agenda atualizada
     * @throws IllegalStateException se a agenda não estiver disponível
     */
    public Agenda agendar(Agenda agenda, Paciente paciente, Double valor) {
        if (agenda.getStatus() != StatusAgenda.DISPONIVEL && agenda.getStatus() != StatusAgenda.CANCELADO) {
            throw new IllegalStateException("Esta agenda não está disponível para agendamento");
        }
        agenda.setPaciente(paciente);
        agenda.setValor(valor);
        agenda.setStatus(StatusAgenda.AGENDADO);
        return agendaRepository.save(agenda);
    }

    /**
     * Cancela uma agenda, alterando seu status para CANCELADO.
     * Se houver uma consulta associada, ela será excluída.
     * 
     * @param id ID da agenda a ser cancelada
     * @throws IllegalStateException se a agenda não for encontrada
     */
    public void cancelar(Long id) {
        Optional<Agenda> agendaOpt = agendaRepository.findById(id);
        if (agendaOpt.isPresent()) {
            Agenda agenda = agendaOpt.get();
            
//            // Se houver uma consulta associada, exclui a consulta
//            if (agenda.getConsulta() != null) {
//                Consulta consulta = agenda.getConsulta();
//                agenda.setConsulta(null);
//                consultaService.excluir(consulta.getId());
//            }
            
            // Altera o status da agenda para CANCELADO
            agenda.setStatus(StatusAgenda.CANCELADO);
            agendaRepository.save(agenda);
        } else {
            throw new IllegalStateException("Agenda não encontrada");
        }
    }

    /**
     * Exclui uma agenda pelo seu ID.
     * 
     * @param id ID da agenda a ser excluída
     */
    public void excluir(Long id) {
        agendaRepository.deleteById(id);
    }

    public Consulta gerarConsulta(Agenda agenda) {
        logger.info("Iniciando o método gerarConsulta para a agenda ID: {}", agenda.getId());
        if (agenda.getStatus() != StatusAgenda.AGENDADO) {
            logger.warn("Tentativa de gerar consulta para agenda não agendada. ID: {}", agenda.getId());
            throw new IllegalStateException("A agenda não está agendada");
        }

        Consulta consulta = new Consulta();
        consulta.setValor(agenda.getValor()); // Usa o valor salvo no agendamento        consulta.setValor(2); // Definindo o valor da consulta com base no valor da agenda
        consulta.setData(agenda.getDataHoraInicio());
        consulta.setMedico(agenda.getMedico());
        consulta.setPaciente(agenda.getPaciente());
        consulta.setAgenda(agenda);
        logger.info("Criada nova instância de Consulta para agenda ID: {}", agenda.getId());

        try {
            consultaService.salvar(consulta);
            logger.info("Consulta salva com sucesso. ID da Consulta: {}", consulta.getId());
        } catch (Exception e) {
            logger.error("Erro ao salvar a consulta para agenda ID: {}. Erro: {}", agenda.getId(), e.getMessage(), e);
            throw new RuntimeException("Falha ao salvar a consulta: " + e.getMessage(), e);
        }

        // Vincula a consulta à agenda
        agenda.setConsulta(consulta);

        // Salva a agenda atualizada
        try {
            agendaRepository.save(agenda);
            logger.info("Agenda atualizada com sucesso após vincular a consulta. ID da Agenda: {}", agenda.getId());
        } catch (Exception e) {
            logger.error("Erro ao atualizar a agenda após vincular a consulta. ID da Agenda: {}. Erro: {}", agenda.getId(), e.getMessage(), e);
            throw new RuntimeException("Falha ao atualizar a agenda: " + e.getMessage(), e);
        }

        logger.info("Método gerarConsulta finalizado com sucesso para a agenda ID: {}", agenda.getId());
        return consulta;
    }
}