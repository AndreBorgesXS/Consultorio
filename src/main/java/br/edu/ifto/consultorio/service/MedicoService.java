package br.edu.ifto.consultorio.service;

import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.repository.MedicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Serviço responsável pela lógica de negócio relacionada aos médicos.
 * Utiliza o repositório para acessar os dados e implementa regras de negócio adicionais quando necessário.
 */
@Service
public class MedicoService {

    private final MedicoRepository medicoRepository;

    @Autowired
    public MedicoService(MedicoRepository medicoRepository) {
        this.medicoRepository = medicoRepository;
    }

    /**
     * Lista todos os médicos cadastrados.
     * 
     * @return Lista de todos os médicos
     */
    public List<Medico> listarTodos() {
        return medicoRepository.findAll();
    }

    /**
     * Busca um médico pelo seu ID.
     * 
     * @param id ID do médico a ser buscado
     * @return Optional contendo o médico, se encontrado
     */
    public Optional<Medico> buscarPorId(Long id) {
        return medicoRepository.findById(id);
    }

    /**
     * Busca médicos pelo nome ou parte do nome.
     * Utiliza a consulta HQL implementada no repositório.
     * 
     * @param nome Nome ou parte do nome a ser buscado
     * @return Lista de médicos que correspondem ao critério de busca
     */
    public List<Medico> buscarPorNome(String nome) {
        return medicoRepository.buscarPorNome(nome);
    }

    /**
     * Salva ou atualiza um médico.
     * 
     * @param medico Médico a ser salvo ou atualizado
     * @return Médico salvo com ID atualizado
     */
    public Medico salvar(Medico medico) {
        return medicoRepository.save(medico);
    }

    /**
     * Exclui um médico pelo seu ID.
     * 
     * @param id ID do médico a ser excluído
     */
    public void excluir(Long id) {
        medicoRepository.deleteById(id);
    }
}