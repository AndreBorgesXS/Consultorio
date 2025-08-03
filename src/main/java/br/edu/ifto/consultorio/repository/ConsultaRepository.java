package br.edu.ifto.consultorio.repository;

import br.edu.ifto.consultorio.model.Consulta;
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
 * Repositório responsável pelas operações de persistência da entidade Consulta.
 * Estende JpaRepository para herdar métodos básicos de CRUD e consultas.
 * 
 * @Repository indica que esta interface é um componente Spring de repositório.
 */
@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    
    /**
     * Busca consultas por data utilizando HQL.
     * A consulta filtra consultas que ocorrem em uma data específica (ignorando a hora).
     * 
     * @param data A data para buscar consultas
     * @return Lista de consultas agendadas na data especificada
     */
    @Query("FROM Consulta c WHERE CAST(c.data AS LocalDate) = :data")
    List<Consulta> buscarPorData(@Param("data") LocalDate data);
    
    /**
     * Busca consultas em um intervalo de datas utilizando HQL.
     * 
     * @param dataInicio A data inicial do intervalo
     * @param dataFim A data final do intervalo
     * @return Lista de consultas agendadas no intervalo especificado
     */
    @Query("FROM Consulta c WHERE c.data BETWEEN :dataInicio AND :dataFim")
    List<Consulta> buscarPorPeriodo(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);
    
    /**
     * Busca consultas de um médico específico.
     * 
     * @param medico O médico para buscar consultas
     * @return Lista de consultas do médico especificado
     */
    List<Consulta> findByMedico(Medico medico);
    
    /**
     * Busca consultas de um paciente específico.
     * 
     * @param paciente O paciente para buscar consultas
     * @return Lista de consultas do paciente especificado
     */
    List<Consulta> findByPaciente(Paciente paciente);
}