package br.edu.ifto.consultorio.controller;

import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.model.Usuario;
import br.edu.ifto.consultorio.service.MedicoService;
import br.edu.ifto.consultorio.service.PacienteService;
import br.edu.ifto.consultorio.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class UsuarioController {
    
    @Autowired
    private UsuarioService usuarioService;
    
    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                       @RequestParam(value = "logout", required = false) String logout,
                       Model model) {
        if (error != null) {
            model.addAttribute("erro", "Usuário ou senha inválidos!");
        }
        if (logout != null) {
            model.addAttribute("mensagem", "Logout realizado com sucesso!");
        }
        return "auth/login";
    }
    
    @GetMapping("/cadastro")
    public String cadastro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "auth/cadastro";
    }
    
    @Autowired
    private MedicoService medicoService;
    
    @Autowired
    private PacienteService pacienteService;
    
    @PostMapping("/usuarios/salvar")
    public String salvar(@Valid @ModelAttribute Usuario usuario,
                        BindingResult result,
                        RedirectAttributes redirectAttributes,
                        Model model,
                        @RequestParam(value = "crm", required = false) String crm) {
        
        if (result.hasErrors()) {
            return "auth/cadastro";
        }
        
        if (usuarioService.existePorUsername(usuario.getUsername())) {
            model.addAttribute("erro", "Nome de usuário já existe!");
            return "auth/cadastro";
        }
        
        try {
            // Salvar o usuário
            Usuario usuarioSalvo = usuarioService.salvar(usuario);
            
            // Se for médico, criar um registro de médico
            if (usuario.getRole() == Usuario.Role.MEDICO) {
                Medico medico = new Medico();
                medico.setNome(usuario.getNomeCompleto());
                medico.setEspecialidade("Não Informada"); // Definir uma especialidade padrão
                
                // Usar o CRM informado ou definir como pendente se não foi informado
                if (crm != null && !crm.isEmpty()) {
                    medico.setCrm(crm);
                } else {
                    medico.setCrm("Pendente"); // Valor padrão, pode ser atualizado depois
                }
                
                try {
                    medicoService.salvar(medico);
                } catch (Exception e) {
                    // Se houver erro na validação do CRM
                    model.addAttribute("erro", "Erro ao cadastrar médico: " + e.getMessage());
                    return "auth/cadastro";
                }
            }
            
            // Se for paciente, criar um registro de paciente
            if (usuario.getRole() == Usuario.Role.PACIENTE) {
                Paciente paciente = new Paciente();
                paciente.setNome(usuario.getNomeCompleto());
                paciente.setTelefone("(00) 00000-0000"); // Valor padrão, pode ser atualizado depois
                paciente.setUsuario(usuarioSalvo); // Associar o usuário ao paciente
                pacienteService.salvar(paciente);
            }
            
            redirectAttributes.addFlashAttribute("mensagem", "Usuário cadastrado com sucesso!");
            return "redirect:/login";
        } catch (Exception e) {
            model.addAttribute("erro", "Erro ao cadastrar usuário: " + e.getMessage());
            return "auth/cadastro";
        }
    }
    
    @GetMapping("/admin/usuarios")
    public String listarUsuarios(Model model) {
        model.addAttribute("usuarios", usuarioService.listarTodos());
        return "admin/usuarios";
    }
    
    @GetMapping("/admin/usuarios/{id}")
    public String visualizarUsuario(@PathVariable Long id, Model model) {
        Optional<Usuario> usuario = usuarioService.buscarPorId(id);
        if (usuario.isPresent()) {
            model.addAttribute("usuario", usuario.get());
            return "admin/usuario-detalhes";
        }
        return "redirect:/admin/usuarios";
    }
    
    @GetMapping("/admin/usuarios/{id}/editar")
    public String editarUsuarioForm(@PathVariable Long id, Model model) {
        Optional<Usuario> usuario = usuarioService.buscarPorId(id);
        if (usuario.isPresent()) {
            model.addAttribute("usuario", usuario.get());
            model.addAttribute("roles", Usuario.Role.values());
            return "admin/usuario-editar";
        }
        return "redirect:/admin/usuarios";
    }
    
    @PostMapping("/admin/usuarios/{id}/editar")
    public String editarUsuario(@PathVariable Long id, @Valid Usuario usuario, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/usuario-editar";
        }
        
        Optional<Usuario> usuarioAtualizado = usuarioService.atualizar(id, usuario);
        if (usuarioAtualizado.isPresent()) {
            redirectAttributes.addFlashAttribute("mensagem", "Usuário atualizado com sucesso!");
        } else {
            redirectAttributes.addFlashAttribute("erro", "Erro ao atualizar usuário!");
        }
        
        return "redirect:/admin/usuarios";
    }
    
    @PostMapping("/admin/usuarios/{id}/ativar")
    public String ativarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuario = usuarioService.ativar(id);
        if (usuario.isPresent()) {
            redirectAttributes.addFlashAttribute("mensagem", "Usuário ativado com sucesso!");
        } else {
            redirectAttributes.addFlashAttribute("erro", "Erro ao ativar usuário!");
        }
        
        return "redirect:/admin/usuarios";
    }
    
    @PostMapping("/admin/usuarios/{id}/desativar")
    public String desativarUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Usuario> usuario = usuarioService.desativar(id);
        if (usuario.isPresent()) {
            redirectAttributes.addFlashAttribute("mensagem", "Usuário desativado com sucesso!");
        } else {
            redirectAttributes.addFlashAttribute("erro", "Erro ao desativar usuário!");
        }
        
        return "redirect:/admin/usuarios";
    }
    
    @PostMapping("/admin/usuarios/{id}/excluir")
    public String excluirUsuario(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.deletar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Usuário excluído com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao excluir usuário!");
        }
        
        return "redirect:/admin/usuarios";
    }
}