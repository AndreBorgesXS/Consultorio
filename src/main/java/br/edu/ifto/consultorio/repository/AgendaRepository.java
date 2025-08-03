package br.edu.ifto.consultorio.repository;

import br.edu.ifto.consultorio.model.Agenda;
import br.edu.ifto.consultorio.model.Agenda.StatusAgenda;
import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Repositório responsável pelas operações de persistência da entidade Agenda.
 * Estende JpaRepository para herdar métodos básicos de CRUD e consultas.
 * 
 * @Repository indica que esta interface é um componente Spring de repositório.
 */
@Repository
public interface AgendaRepository extends JpaRepository<Agenda, Long> {
    
    /**
     * Busca agendas por status.
     * 
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas com o status especificado
     */
    List<Agenda> findByStatus(StatusAgenda status);
    
    /**
     * Busca agendas por médico e status.
     * 
     * @param medico O médico associado às agendas
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas do médico com o status especificado
     */
    List<Agenda> findByMedicoAndStatus(Medico medico, StatusAgenda status);
    
    /**
     * Busca agendas por data e status utilizando HQL.
     * A consulta filtra agendas que ocorrem em uma data específica (ignorando a hora).
     * 
     * @param data A data para buscar agendas
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas na data e com o status especificados
     */
    @Query("FROM Agenda a WHERE CAST(a.dataHoraInicio AS LocalDate) = :data AND a.status = :status")
    List<Agenda> buscarPorDataEStatus(@Param("data") LocalDate data, @Param("status") StatusAgenda status);
    
    /**
     * Busca agendas em um intervalo de datas e com um status específico utilizando HQL.
     * 
     * @param dataInicio A data inicial do intervalo
     * @param dataFim A data final do intervalo
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas no intervalo e com o status especificados
     */
    @Query("FROM Agenda a WHERE a.dataHoraInicio BETWEEN :dataInicio AND :dataFim AND a.status = :status")
    List<Agenda> buscarPorPeriodoEStatus(
            @Param("dataInicio") LocalDateTime dataInicio, 
            @Param("dataFim") LocalDateTime dataFim, 
            @Param("status") StatusAgenda status);
    
    /**
     * Busca agendas por médico em um intervalo de datas e com um status específico utilizando HQL.
     * 
     * @param medico O médico associado às agendas
     * @param dataInicio A data inicial do intervalo
     * @param dataFim A data final do intervalo
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas do médico no intervalo e com o status especificados
     */
    @Query("FROM Agenda a WHERE a.medico = :medico AND a.dataHoraInicio BETWEEN :dataInicio AND :dataFim AND a.status = :status")
    List<Agenda> buscarPorMedicoEPeriodoEStatus(
            @Param("medico") Medico medico,
            @Param("dataInicio") LocalDateTime dataInicio, 
            @Param("dataFim") LocalDateTime dataFim, 
            @Param("status") StatusAgenda status);
    
    /**
     * Busca agendas por paciente.
     * 
     * @param paciente O paciente associado às agendas
     * @return Lista de agendas do paciente
     */
    List<Agenda> findByPaciente(Paciente paciente);
    
    /**
     * Busca agendas por paciente e status.
     * 
     * @param paciente O paciente associado às agendas
     * @param status O status da agenda (DISPONIVEL, AGENDADO, CANCELADO)
     * @return Lista de agendas do paciente com o status especificado
     */
    List<Agenda> findByPacienteAndStatus(Paciente paciente, StatusAgenda status);
}