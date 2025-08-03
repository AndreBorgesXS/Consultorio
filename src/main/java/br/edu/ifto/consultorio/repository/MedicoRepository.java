package br.edu.ifto.consultorio.repository;

import br.edu.ifto.consultorio.model.Medico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório responsável pelas operações de persistência da entidade Medico.
 * Estende JpaRepository para herdar métodos básicos de CRUD e consultas.
 * 
 * @Repository indica que esta interface é um componente Spring de repositório.
 */
@Repository
public interface MedicoRepository extends JpaRepository<Medico, Long> {
    
    /**
     * Busca médicos pelo nome utilizando HQL.
     * A consulta usa LIKE para encontrar correspondências parciais, ignorando maiúsculas/minúsculas.
     * 
     * @param nome O nome ou parte do nome do médico a ser buscado
     * @return Lista de médicos que correspondem ao critério de busca
     */
    @Query("FROM Medico m WHERE LOWER(m.nome) LIKE LOWER(CONCAT('%', :nome, '%'))")
    List<Medico> buscarPorNome(@Param("nome") String nome);
}