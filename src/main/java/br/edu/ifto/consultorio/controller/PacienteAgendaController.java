package br.edu.ifto.consultorio.controller;

import br.edu.ifto.consultorio.model.*;
import br.edu.ifto.consultorio.service.AgendaService;
import br.edu.ifto.consultorio.service.ConsultaService;
import br.edu.ifto.consultorio.service.MedicoService;
import br.edu.ifto.consultorio.service.PacienteService;
import br.edu.ifto.consultorio.service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controller para gerenciar as agendas disponíveis para pacientes
 */
@Controller
@RequestMapping("/pacientes/agendas")
public class PacienteAgendaController {

    @Autowired
    private AgendaService agendaService;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ConsultaService consultaService;

    @Autowired
    private UsuarioService usuarioService;

    /**
     * Lista todas as agendas disponíveis para o paciente
     */
    @GetMapping
    public String listarAgendasDisponiveis(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate data,
            @RequestParam(required = false) Long medicoId,
            Model model) {

        List<Agenda> agendas;

        if (medicoId != null) {
            Optional<Medico> medico = medicoService.buscarPorId(medicoId);
            if (medico.isPresent()) {
                if (data != null) {
                    // Filtro por médico e data
                    agendas = agendaService.buscarDisponiveisPorMedicoEData(medico.get(), data);
                } else {
                    // Filtro apenas por médico
                    agendas = agendaService.listarDisponiveisPorMedico(medico.get());
                }
                model.addAttribute("medicoSelecionado", medico.get());
            } else {
                agendas = agendaService.listarDisponiveis();
            }
        } else if (data != null) {
            // Filtro apenas por data
            agendas = agendaService.buscarDisponiveisPorData(data);
            model.addAttribute("dataSelecionada", data);
        } else {
            // Sem filtros, lista todas as disponíveis
            agendas = agendaService.listarDisponiveis();
        }

        model.addAttribute("agendas", agendas);
        model.addAttribute("medicos", medicoService.listarTodos());
        return "pacientes/agendas";
    }
    
    /**
     * Lista todas as agendas do paciente logado (consultas agendadas)
     */
    @GetMapping("/minhas-agendas")
    public String listarMinhasAgendas(Model model) {
        // Obter o paciente logado
        Paciente pacienteLogado = getPacienteLogado();
        if (pacienteLogado == null) {
            return "redirect:/";
        }
        
        // Buscar agendas agendadas do paciente
        List<Agenda> agendasAgendadas = agendaService.listarAgendadasPorPaciente(pacienteLogado);
        
        model.addAttribute("paciente", pacienteLogado);
        model.addAttribute("agendasAgendadas", agendasAgendadas);
        return "pacientes/minhas-agendas";
    }
    
    /**
     * Cancela uma consulta agendada
     */
    @GetMapping("/cancelar/{id}")
    public String cancelarAgenda(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Agenda> agendaOpt = agendaService.buscarPorId(id);
        
        if (!agendaOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("erro", "Agenda não encontrada!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        Agenda agenda = agendaOpt.get();
        Paciente pacienteLogado = getPacienteLogado();
        
        // Verificar se a agenda pertence ao paciente logado
        if (pacienteLogado == null || agenda.getPaciente() == null || 
            !agenda.getPaciente().getId().equals(pacienteLogado.getId())) {
            redirectAttributes.addFlashAttribute("erro", "Você não tem permissão para cancelar esta agenda!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        try {
            // Cancelar a agenda
            agendaService.cancelar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Consulta cancelada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao cancelar consulta: " + e.getMessage());
        }
        
        return "redirect:/pacientes/agendas/minhas-agendas";
    }
    
    /**
     * Exibe o formulário para remarcar uma consulta
     */
    @GetMapping("/remarcar/{id}")
    public String formRemarcarConsulta(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<Agenda> agendaOpt = agendaService.buscarPorId(id);
        
        if (!agendaOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("erro", "Agenda não encontrada!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        Agenda agenda = agendaOpt.get();
        Paciente pacienteLogado = getPacienteLogado();
        
        // Verificar se a agenda pertence ao paciente logado
        if (pacienteLogado == null || agenda.getPaciente() == null || 
            !agenda.getPaciente().getId().equals(pacienteLogado.getId())) {
            redirectAttributes.addFlashAttribute("erro", "Você não tem permissão para remarcar esta agenda!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        // Buscar agendas disponíveis do mesmo médico
        List<Agenda> agendasDisponiveis = agendaService.listarDisponiveisPorMedico(agenda.getMedico());
        
        model.addAttribute("agendaAtual", agenda);
        model.addAttribute("agendasDisponiveis", agendasDisponiveis);
        model.addAttribute("paciente", pacienteLogado);
        
        return "pacientes/remarcar";
    }
    
    /**
     * Processa a remarcação de uma consulta
     */
    @PostMapping("/remarcar")
    public String remarcarConsulta(
            @RequestParam Long agendaAtualId,
            @RequestParam Long novaAgendaId,
            RedirectAttributes redirectAttributes) {
        
        Optional<Agenda> agendaAtualOpt = agendaService.buscarPorId(agendaAtualId);
        Optional<Agenda> novaAgendaOpt = agendaService.buscarPorId(novaAgendaId);
        
        if (!agendaAtualOpt.isPresent() || !novaAgendaOpt.isPresent()) {
            redirectAttributes.addFlashAttribute("erro", "Agenda não encontrada!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        Agenda agendaAtual = agendaAtualOpt.get();
        Agenda novaAgenda = novaAgendaOpt.get();
        Paciente pacienteLogado = getPacienteLogado();
        
        // Verificar se a agenda pertence ao paciente logado
        if (pacienteLogado == null || agendaAtual.getPaciente() == null || 
            !agendaAtual.getPaciente().getId().equals(pacienteLogado.getId())) {
            redirectAttributes.addFlashAttribute("erro", "Você não tem permissão para remarcar esta agenda!");
            return "redirect:/pacientes/agendas/minhas-agendas";
        }
        
        // Verificar se a nova agenda está disponível
        if (novaAgenda.getStatus() != Agenda.StatusAgenda.DISPONIVEL) {
            redirectAttributes.addFlashAttribute("erro", "A nova agenda selecionada não está mais disponível!");
            return "redirect:/pacientes/agendas/remarcar/" + agendaAtualId;
        }
        
        try {
            // Cancelar a agenda atual
            agendaService.cancelar(agendaAtualId);
            
            // Agendar na nova agenda
            agendaService.agendar(novaAgenda, pacienteLogado, agendaAtual.getValor());
            
            redirectAttributes.addFlashAttribute("mensagem", "Consulta remarcada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao remarcar consulta: " + e.getMessage());
        }
        
        return "redirect:/pacientes/agendas/minhas-agendas";
    }

    /**
     * Exibe o formulário para agendar uma consulta
     */
    @GetMapping("/agendar/{id}")
    public String formAgendarConsulta(@PathVariable Long id, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (agenda.isPresent() && agenda.get().isDisponivel()) {
            // Obter o paciente logado
            Paciente pacienteLogado = getPacienteLogado();
            if (pacienteLogado == null) {
                return "redirect:/pacientes/agendas";
            }

            Consulta consulta = new Consulta();
            consulta.setData(agenda.get().getDataHoraInicio());
            consulta.setMedico(agenda.get().getMedico());
            consulta.setPaciente(pacienteLogado);

            model.addAttribute("agenda", agenda.get());
            model.addAttribute("consulta", consulta);
            model.addAttribute("paciente", pacienteLogado);
            return "pacientes/agendar";
        }
        return "redirect:/pacientes/agendas";
    }

    /**
     * Processa o agendamento da consulta
     */
    @PostMapping("/agendar/{id}")
    public String agendarConsulta(@PathVariable Long id, @Valid @ModelAttribute Consulta consulta,
                                 BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (!agenda.isPresent() || !agenda.get().isDisponivel()) {
            redirectAttributes.addFlashAttribute("erro", "Agenda não disponível para agendamento!");
            return "redirect:/pacientes/agendas";
        }

        // Obter o paciente logado
        Paciente pacienteLogado = getPacienteLogado();
        if (pacienteLogado == null) {
            return "redirect:/pacientes/agendas";
        }

        // Garantir que o paciente da consulta seja o paciente logado
        consulta.setPaciente(pacienteLogado);

        if (result.hasErrors()) {
            model.addAttribute("agenda", agenda.get());
            model.addAttribute("paciente", pacienteLogado);
            return "pacientes/agendar";
        }

        try {
            // Agendar a consulta
            agendaService.agendar(agenda.get(), pacienteLogado, consulta.getValor());
            
            // Salvar a consulta
            consulta.setData(agenda.get().getDataHoraInicio());
            consulta.setMedico(agenda.get().getMedico());
            consultaService.salvar(consulta);
            
            redirectAttributes.addFlashAttribute("mensagem", "Consulta agendada com sucesso!");
            return "redirect:/consultas/paciente";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", "Erro ao agendar consulta: " + e.getMessage());
            return "redirect:/pacientes/agendas";
        }
    }

    /**
     * Método auxiliar para obter o paciente logado
     */
    private Paciente getPacienteLogado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        
        // Busca o usuário logado
        Optional<Usuario> usuarioOpt = usuarioService.buscarPorUsername(username);
        if (usuarioOpt.isPresent() && usuarioOpt.get().getRole() == Usuario.Role.PACIENTE) {
            Usuario usuario = usuarioOpt.get();
            
            // Busca o paciente associado ao usuário (pelo username)
            Optional<Paciente> pacienteOpt = pacienteService.buscarPorUsername(usuario.getUsername());
            if (pacienteOpt.isPresent()) {
                return pacienteOpt.get();
            }

        }
        return null;
    }
}