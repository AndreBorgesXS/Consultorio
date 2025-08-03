package br.edu.ifto.consultorio.service;

import br.edu.ifto.consultorio.model.Usuario;
import br.edu.ifto.consultorio.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {
    
    @Autowired
    private UsuarioRepository usuarioRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public Usuario salvar(Usuario usuario) {
        // Criptografa a senha antes de salvar
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        return usuarioRepository.save(usuario);
    }
    
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }
    
    public boolean existePorUsername(String username) {
        return usuarioRepository.existsByUsername(username);
    }
    
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }
    
    public Optional<Usuario> buscarPorId(Long id) {
        return usuarioRepository.findById(id);
    }
    
    public void deletar(Long id) {
        usuarioRepository.deleteById(id);
    }
    
    /**
     * Ativa um usuário pelo seu ID.
     * 
     * @param id ID do usuário a ser ativado
     * @return O usuário ativado ou vazio se não encontrado
     */
    public Optional<Usuario> ativar(Long id) {
        Optional<Usuario> usuarioOpt = buscarPorId(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setAtivo(true);
            return Optional.of(usuarioRepository.save(usuario));
        }
        return Optional.empty();
    }
    
    /**
     * Desativa um usuário pelo seu ID.
     * 
     * @param id ID do usuário a ser desativado
     * @return O usuário desativado ou vazio se não encontrado
     */
    public Optional<Usuario> desativar(Long id) {
        Optional<Usuario> usuarioOpt = buscarPorId(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setAtivo(false);
            return Optional.of(usuarioRepository.save(usuario));
        }
        return Optional.empty();
    }
    
    /**
     * Atualiza um usuário existente.
     * 
     * @param id ID do usuário a ser atualizado
     * @param usuarioAtualizado Dados atualizados do usuário
     * @return O usuário atualizado ou vazio se não encontrado
     */
    public Optional<Usuario> atualizar(Long id, Usuario usuarioAtualizado) {
        Optional<Usuario> usuarioOpt = buscarPorId(id);
        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            usuario.setNomeCompleto(usuarioAtualizado.getNomeCompleto());
            usuario.setRole(usuarioAtualizado.getRole());
            
            // Atualiza a senha apenas se uma nova senha for fornecida
            if (usuarioAtualizado.getPassword() != null && !usuarioAtualizado.getPassword().isEmpty()) {
                usuario.setPassword(passwordEncoder.encode(usuarioAtualizado.getPassword()));
            }
            
            return Optional.of(usuarioRepository.save(usuario));
        }
        return Optional.empty();
    }
}