package br.edu.ifto.consultorio.repository;

import br.edu.ifto.consultorio.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    /**
        * Busca um usuário pelo nome de usuário.
        * Utiliza a convenção de nomenclatura do Spring Data JPA para criar a consulta automaticamente.
        * @param username O nome de usuário a ser buscado
        * @return Um Optional contendo o usuário se encontrado, ou vazio se não existir
    */
    Optional<Usuario> findByUsername(String username);
    
    boolean existsByUsername(String username);
}