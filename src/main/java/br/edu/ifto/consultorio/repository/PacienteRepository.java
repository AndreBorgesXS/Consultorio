package br.edu.ifto.consultorio.repository;

import br.edu.ifto.consultorio.model.Paciente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelas operações de persistência da entidade Paciente.
 * Estende JpaRepository para herdar métodos básicos de CRUD e consultas.
 * 
 * @Repository indica que esta interface é um componente Spring de repositório.
 */
@Repository
public interface PacienteRepository extends JpaRepository<Paciente, Long> {
    
    /**
     * Busca pacientes pelo nome utilizando HQL.
     * A consulta usa LIKE para encontrar correspondências parciais, ignorando maiúsculas/minúsculas.
     * 
     * @param nome O nome ou parte do nome do paciente a ser buscado
     * @return Lista de pacientes que correspondem ao critério de busca
     */
    @Query("FROM Paciente p WHERE LOWER(p.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Paciente> buscarPorNome(@Param("nome") String nome);

    Optional<Paciente> findByUsuarioUsername(String username);
}