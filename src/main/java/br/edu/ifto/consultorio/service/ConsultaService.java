package br.edu.ifto.consultorio.service;

import br.edu.ifto.consultorio.model.Consulta;
import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela lógica de negócio relacionada às consultas.
 * Utiliza o repositório para acessar os dados e implementa regras de negócio adicionais quando necessário.
 */
@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;

    @Autowired
    public ConsultaService(ConsultaRepository consultaRepository) {
        this.consultaRepository = consultaRepository;
    }

    /**
     * Lista todas as consultas cadastradas.
     * 
     * @return Lista de todas as consultas
     */
    public List<Consulta> listarTodas() {
        return consultaRepository.findAll();
    }

    /**
     * Busca uma consulta pelo seu ID.
     * 
     * @param id ID da consulta a ser buscada
     * @return Optional contendo a consulta, se encontrada
     */
    public Optional<Consulta> buscarPorId(Long id) {
        return consultaRepository.findById(id);
    }

    /**
     * Busca consultas por data específica.
     * Utiliza a consulta HQL implementada no repositório.
     * 
     * @param data Data para buscar consultas
     * @return Lista de consultas na data especificada
     */
    public List<Consulta> buscarPorData(LocalDate data) {
        return consultaRepository.buscarPorData(data);
    }

    /**
     * Busca consultas em um intervalo de datas.
     * Utiliza a consulta HQL implementada no repositório.
     * 
     * @param dataInicio Data inicial do intervalo
     * @param dataFim Data final do intervalo
     * @return Lista de consultas no intervalo especificado
     */
    public List<Consulta> buscarPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        LocalDateTime inicio = dataInicio.atStartOfDay();
        LocalDateTime fim = dataFim.atTime(LocalTime.MAX);
        return consultaRepository.buscarPorPeriodo(inicio, fim);
    }

    /**
     * Salva ou atualiza uma consulta.
     * 
     * @param consulta Consulta a ser salva ou atualizada
     * @return Consulta salva com ID atualizado
     */
    public Consulta salvar(Consulta consulta) {
        return consultaRepository.save(consulta);
    }

    /**
     * Exclui uma consulta pelo seu ID.
     * 
     * @param id ID da consulta a ser excluída
     */
    public void excluir(Long id) {
        consultaRepository.deleteById(id);
    }
    
    /**
     * Busca consultas de um médico específico.
     * 
     * @param medico O médico para buscar consultas
     * @return Lista de consultas do médico especificado
     */
    public List<Consulta> buscarPorMedico(Medico medico) {
        return consultaRepository.findByMedico(medico);
    }
    
    /**
     * Busca consultas de um paciente específico.
     * 
     * @param paciente O paciente para buscar consultas
     * @return Lista de consultas do paciente especificado
     */
    public List<Consulta> buscarPorPaciente(Paciente paciente) {
        return consultaRepository.findByPaciente(paciente);
    }
}