package br.edu.ifto.consultorio.service;

import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.repository.PacienteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela lógica de negócio relacionada aos pacientes.
 * Utiliza o repositório para acessar os dados e implementa regras de negócio adicionais quando necessário.
 */
@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    @Autowired
    public PacienteService(PacienteRepository pacienteRepository) {
        this.pacienteRepository = pacienteRepository;
    }

    /**
     * Lista todos os pacientes cadastrados.
     * 
     * @return Lista de todos os pacientes
     */
    public List<Paciente> listarTodos() {
        return pacienteRepository.findAll();
    }

    /**
     * Busca um paciente pelo seu ID.
     * 
     * @param id ID do paciente a ser buscado
     * @return Optional contendo o paciente, se encontrado
     */
    public Optional<Paciente> buscarPorId(Long id) {
        return pacienteRepository.findById(id);
    }

    /**
     * Busca pacientes pelo nome ou parte do nome.
     * Utiliza a consulta HQL implementada no repositório.
     * 
     * @param nome Nome ou parte do nome a ser buscado
     * @return Lista de pacientes que correspondem ao critério de busca
     */
    public List<Paciente> buscarPorNome(String nome) {
        return pacienteRepository.buscarPorNome(nome);
    }

    /**
     * Busca um paciente pelo username.
     *
     * @param username Username do paciente a ser buscado
     * @return Optional contendo o paciente, se encontrado
     */
    public Optional<Paciente> buscarPorUsername(String username) {
        return pacienteRepository.findByUsuarioUsername(username);
    }

    /**
     * Salva ou atualiza um paciente.
     * 
     * @param paciente Paciente a ser salvo ou atualizado
     * @return Paciente salvo com ID atualizado
     */
    public Paciente salvar(Paciente paciente) {
        return pacienteRepository.save(paciente);
    }

    /**
     * Exclui um paciente pelo seu ID.
     * 
     * @param id ID do paciente a ser excluído
     */
    public void excluir(Long id) {
        pacienteRepository.deleteById(id);
    }
}