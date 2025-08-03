package br.edu.ifto.consultorio.controller;

import br.edu.ifto.consultorio.model.Agenda;
import br.edu.ifto.consultorio.model.Consulta;
import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.model.Usuario;
import br.edu.ifto.consultorio.model.Usuario.Role;
import br.edu.ifto.consultorio.service.AgendaService;
import br.edu.ifto.consultorio.service.ConsultaService;
import br.edu.ifto.consultorio.service.MedicoService;
import br.edu.ifto.consultorio.service.PacienteService;
import br.edu.ifto.consultorio.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.format.annotation.DateTimeFormat;

@Controller
public class ConsultorioController {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private ConsultaService consultaService;
    
    @Autowired
    private UsuarioService usuarioService;

    // Página inicial
    @GetMapping("/")
    public String home() {
        return "index";
    }
    
    // Controladores para Paciente
    @GetMapping("/pacientes")
    public String listarPacientes(@RequestParam(required = false) String nome, Model model) {
        List<Paciente> pacientes;
        if (nome != null && !nome.isEmpty()) {
            pacientes = pacienteService.buscarPorNome(nome);
            model.addAttribute("filtroNome", nome);
        } else {
            pacientes = pacienteService.listarTodos();
        }
        model.addAttribute("pacientes", pacientes);
        return "pacientes/lista";
    }

    @GetMapping("/pacientes/{id}")
    public String visualizarPaciente(@PathVariable Long id, Model model) {
        Optional<Paciente> paciente = pacienteService.buscarPorId(id);
        if (paciente.isPresent()) {
            model.addAttribute("paciente", paciente.get());
            return "pacientes/visualizar";
        }
        return "redirect:/pacientes";
    }

    @GetMapping("/pacientes/novo")
    public String formNovoPaciente(Model model) {
        model.addAttribute("paciente", new Paciente());
        return "pacientes/form";
    }

    @PostMapping("/pacientes/salvar")
    public String salvarPaciente(@Valid @ModelAttribute Paciente paciente, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            return "pacientes/form";
        }
        pacienteService.salvar(paciente);
        redirectAttributes.addFlashAttribute("mensagem", "Paciente salvo com sucesso!");
        return "redirect:/pacientes";
    }

    @GetMapping("/pacientes/editar/{id}")
    public String formEditarPaciente(@PathVariable Long id, Model model) {
        Optional<Paciente> paciente = pacienteService.buscarPorId(id);
        if (paciente.isPresent()) {
            model.addAttribute("paciente", paciente.get());
            return "pacientes/form";
        }
        return "redirect:/pacientes";
    }

    @GetMapping("/pacientes/excluir/{id}")
    public String excluirPaciente(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        pacienteService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Paciente excluído com sucesso!");
        return "redirect:/pacientes";
    }

    @GetMapping("/pacientes/{id}/consultas")
    public String listarConsultasDoPaciente(@PathVariable Long id, Model model) {
        Optional<Paciente> paciente = pacienteService.buscarPorId(id);
        if (paciente.isPresent()) {
            model.addAttribute("paciente", paciente.get());
            model.addAttribute("consultas", paciente.get().getConsultas());
            return "pacientes/consultas";
        }
        return "redirect:/pacientes";
    }

    // Controladores para Médico
    @GetMapping("/medicos")
    public String listarMedicos(@RequestParam(required = false) String nome, Model model) {
        List<Medico> medicos;
        if (nome != null && !nome.isEmpty()) {
            medicos = medicoService.buscarPorNome(nome);
            model.addAttribute("filtroNome", nome);
        } else {
            medicos = medicoService.listarTodos();
        }
        model.addAttribute("medicos", medicos);
        return "medicos/lista";
    }

    @GetMapping("/medicos/{id}")
    public String visualizarMedico(@PathVariable Long id, Model model) {
        Optional<Medico> medico = medicoService.buscarPorId(id);
        if (medico.isPresent()) {
            model.addAttribute("medico", medico.get());
            return "medicos/visualizar";
        }
        return "redirect:/medicos";
    }

    @GetMapping("/medicos/novo")
    public String formNovoMedico(Model model) {
        Medico medico = new Medico();
        medico.setEspecialidade("Não Informada"); // Definir uma especialidade padrão
        model.addAttribute("medico", medico);
        return "medicos/form";
    }

    @PostMapping("/medicos/salvar")
    public String salvarMedico(@Valid @ModelAttribute Medico medico, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            return "medicos/form";
        }
        medicoService.salvar(medico);
        redirectAttributes.addFlashAttribute("mensagem", "Médico salvo com sucesso!");
        return "redirect:/medicos";
    }

    @GetMapping("/medicos/editar/{id}")
    public String formEditarMedico(@PathVariable Long id, Model model) {
        Optional<Medico> medico = medicoService.buscarPorId(id);
        if (medico.isPresent()) {
            model.addAttribute("medico", medico.get());
            return "medicos/form";
        }
        return "redirect:/medicos";
    }

    @GetMapping("/medicos/excluir/{id}")
    public String excluirMedico(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        medicoService.excluir(id);
        redirectAttributes.addFlashAttribute("mensagem", "Médico excluído com sucesso!");
        return "redirect:/medicos";
    }

    @GetMapping("/medicos/{id}/consultas")
    public String listarConsultasDoMedico(@PathVariable Long id, Model model) {
        Optional<Medico> medico = medicoService.buscarPorId(id);
        if (medico.isPresent()) {
            model.addAttribute("medico", medico.get());
            model.addAttribute("consultas", medico.get().getConsultas());
            return "medicos/consultas";
        }
        return "redirect:/medicos";
    }

    // Controladores para Consulta
    @GetMapping("/consultas")
    public String listarConsultas(
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate data,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate dataFim,
            Model model) {
        
        List<Consulta> consultas;
        
        if (data != null) {
            // Busca por data específica
            consultas = consultaService.buscarPorData(data);
            model.addAttribute("filtroData", data);
        } else if (dataInicio != null && dataFim != null) {
            // Busca por período
            consultas = consultaService.buscarPorPeriodo(dataInicio, dataFim);
            model.addAttribute("filtroDataInicio", dataInicio);
            model.addAttribute("filtroDataFim", dataFim);
        } else {
            // Sem filtro, lista todas
            consultas = consultaService.listarTodas();
        }
        
        model.addAttribute("consultas", consultas);
        return "consultas/lista";
    }

    @GetMapping("/consultas/{id}")
    public String visualizarConsulta(@PathVariable Long id, Model model) {
        Optional<Consulta> consulta = consultaService.buscarPorId(id);
        if (consulta.isPresent()) {
            model.addAttribute("consulta", consulta.get());
            return "consultas/visualizar";
        }
        return "redirect:/consultas";
    }

    @GetMapping("/consultas/nova")
    public String formNovaConsulta(Model model) {
        // Verificar se o usuário atual é um paciente
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PACIENTE"))) {
            // Pacientes não podem registrar consultas
            return "redirect:/consultas/paciente";
        }
        
        model.addAttribute("consulta", new Consulta());
        model.addAttribute("pacientes", pacienteService.listarTodos());
        model.addAttribute("medicos", medicoService.listarTodos());
        return "consultas/form";
    }

    @PostMapping("/consultas/salvar")
    public String salvarConsulta(@Valid @ModelAttribute Consulta consulta, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        // Verificar se o usuário atual é um paciente
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PACIENTE"))) {
            // Pacientes não podem salvar consultas
            return "redirect:/consultas/paciente";
        }
        
        if (result.hasErrors()) {
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("medicos", medicoService.listarTodos());
            return "consultas/form";
        }
        consultaService.salvar(consulta);
        redirectAttributes.addFlashAttribute("mensagem", "Consulta salva com sucesso!");
        return "redirect:/consultas";
    }

    @GetMapping("/consultas/editar/{id}")
    public String formEditarConsulta(@PathVariable Long id, Model model) {
        // Verificar se o usuário atual é um paciente
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PACIENTE"))) {
            // Pacientes não podem editar consultas
            return "redirect:/consultas/paciente";
        }
        
        Optional<Consulta> consulta = consultaService.buscarPorId(id);
        if (consulta.isPresent()) {
            model.addAttribute("consulta", consulta.get());
            model.addAttribute("pacientes", pacienteService.listarTodos());
            model.addAttribute("medicos", medicoService.listarTodos());
            return "consultas/form";
        }
        return "redirect:/consultas";
    }

    // Endpoint para excluir consulta foi removido, pois consultas não podem ser excluídas
    
    // Endpoints para usuários logados acessarem suas consultas
    
    /**
     * Endpoint para médicos logados visualizarem suas consultas
     */
    @GetMapping("/consultas/medico")
    public String minhasConsultasMedico(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        // Busca o usuário logado
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);
        if (usuarioOpt.isPresent() && usuarioOpt.get().getRole() == Role.MEDICO) {
            Usuario usuario = usuarioOpt.get();
            
            // Busca o médico associado ao usuário (pelo nome)
            List<Medico> medicos = medicoService.buscarPorNome(usuario.getUsername());
            if (!medicos.isEmpty()) {
                Medico medico = medicos.get(0);
                model.addAttribute("medico", medico);
                model.addAttribute("consultas", medico.getConsultas());
                return "medicos/consultas";
            }
        }
        
        return "redirect:/";
    }
    
    /**
     * Endpoint para pacientes logados visualizarem suas consultas
     */
    @GetMapping("/consultas/paciente")
    public String minhasConsultasPaciente(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        // Busca o usuário logado
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);
        if (usuarioOpt.isPresent() && usuarioOpt.get().getRole() == Role.PACIENTE) {
            Usuario usuario = usuarioOpt.get();
            
            // Busca o paciente associado ao usuário (pelo username)
            Optional<Paciente> pacienteOpt = pacienteService.buscarPorUsername(usuario.getUsername());
            if (pacienteOpt.isPresent()) {
                Paciente paciente = pacienteOpt.get();
                model.addAttribute("paciente", paciente);
                model.addAttribute("consultas", paciente.getConsultas());
                return "pacientes/consultas";
            }

        }
        
        return "redirect:/";
    }
}