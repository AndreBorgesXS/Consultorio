package br.edu.ifto.consultorio.controller;

import br.edu.ifto.consultorio.model.Agenda;
import br.edu.ifto.consultorio.model.Agenda.StatusAgenda;
import br.edu.ifto.consultorio.model.Consulta;
import br.edu.ifto.consultorio.model.Medico;
import br.edu.ifto.consultorio.model.Paciente;
import br.edu.ifto.consultorio.service.AgendaService;
import br.edu.ifto.consultorio.service.ConsultaService;
import br.edu.ifto.consultorio.service.MedicoService;
import br.edu.ifto.consultorio.service.PacienteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador responsável por gerenciar as requisições relacionadas às agendas.
 */
@Controller
@RequestMapping("/agenda")
public class AgendaController {

    @Autowired
    private AgendaService agendaService;

    @Autowired
    private MedicoService medicoService;

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ConsultaService consultaService;

    /**
     * Exibe a página principal de agendas.
     */
    @GetMapping
    public String listarAgendas(
            @RequestParam(required = false) @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate data,
            @RequestParam(required = false) Long medicoId,
            @RequestParam(required = false) String status,
            Model model) {

        List<Agenda> agendas;

        if (medicoId != null) {
            Optional<Medico> medico = medicoService.buscarPorId(medicoId);
            if (medico.isPresent()) {
                if (data != null) {
                    // Busca por médico e data
                    agendas = agendaService.buscarDisponiveisPorMedicoEPeriodo(medico.get(), data, data);
                } else {
                    // Busca só por médico
                    agendas = agendaService.listarDisponiveisPorMedico(medico.get());
                }
                model.addAttribute("medicoSelecionado", medico.get());
            } else {
                agendas = agendaService.listarTodas();
            }
        } else if (data != null) {
            // Busca só por data
            agendas = agendaService.buscarDisponiveisPorData(data);
            model.addAttribute("dataSelecionada", data);
        } else if (status != null && !status.isEmpty()) {
            // Busca por status
            try {
                StatusAgenda statusEnum = StatusAgenda.valueOf(status.toUpperCase());
                if (statusEnum == StatusAgenda.DISPONIVEL) {
                    agendas = agendaService.listarDisponiveis();
                } else {
                    // Para outros status, precisamos implementar métodos adicionais no serviço
                    // Por enquanto, vamos listar todas e filtrar na view
                    agendas = agendaService.listarTodas();
                }
                model.addAttribute("statusSelecionado", statusEnum);
            } catch (IllegalArgumentException e) {
                agendas = agendaService.listarTodas();
            }
        } else {
            // Sem filtros, lista todas
            agendas = agendaService.listarTodas();
        }

        model.addAttribute("agendas", agendas);
        model.addAttribute("medicos", medicoService.listarTodos());
        return "agenda/lista";
    }

    /**
     * Exibe o formulário para criar uma nova agenda individual.
     */
//    @GetMapping("/nova")
//    public String formNovaAgenda(Model model) {
//        model.addAttribute("agenda", new Agenda());
//        model.addAttribute("medicos", medicoService.listarTodos());
//        return "agenda/form";
//    }

    /**
     * Exibe o formulário para criar múltiplas agendas para um médico.
     */
    @GetMapping("/nova-multipla")
    public String formNovaAgendaMultipla(Model model) {
        model.addAttribute("medicos", medicoService.listarTodos());
        return "agenda/form-multipla";
    }

    /**
     * Processa o formulário para criar múltiplas agendas para um médico.
     */
    @PostMapping("/salvar-multipla")
    public String salvarAgendaMultipla(
            @RequestParam Long medicoId,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate dataInicio,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate dataFim,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime horaInicio,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime horaFim,
            @RequestParam Integer duracaoConsulta,
            RedirectAttributes redirectAttributes) {

        try {
            Optional<Medico> medico = medicoService.buscarPorId(medicoId);
            if (medico.isPresent()) {
                List<Agenda> agendas = agendaService.criarAgendas(
                        medico.get(), dataInicio, dataFim, horaInicio, horaFim, duracaoConsulta);
                redirectAttributes.addFlashAttribute("mensagem", 
                        "Foram criadas " + agendas.size() + " agendas com sucesso!");
            } else {
                redirectAttributes.addFlashAttribute("erro", "Médico não encontrado!");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/agenda";
    }

    /**
     * Processa o formulário para criar uma nova agenda individual.
     */
    @PostMapping("/salvar")
    public String salvarAgenda(@Valid @ModelAttribute Agenda agenda, BindingResult result,
                              RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("medicos", medicoService.listarTodos());
            return "agenda/form";
        }

        try {
            // Calcula automaticamente o horário de fim com base na duração
            LocalDateTime dataHoraFim = agenda.getDataHoraInicio().plusMinutes(agenda.getDuracaoConsulta());
            agenda.setDataHoraFim(dataHoraFim);
            agenda.setStatus(StatusAgenda.DISPONIVEL);

            agendaService.salvar(agenda);
            redirectAttributes.addFlashAttribute("mensagem", "Agenda individual criada com sucesso!");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/agenda";
    }

    /**
     * Exibe o formulário para agendar uma consulta em uma agenda disponível.
     */
    @GetMapping("/agendar/{id}")
    public String formAgendarConsulta(@PathVariable Long id, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (agenda.isPresent() && agenda.get().isDisponivel()) {
            Consulta consulta = new Consulta();
            consulta.setData(agenda.get().getDataHoraInicio());
            consulta.setMedico(agenda.get().getMedico());

            model.addAttribute("agenda", agenda.get());
            model.addAttribute("consulta", consulta);
            model.addAttribute("pacientes", pacienteService.listarTodos());
            return "agenda/agendar";
        }
        return "redirect:/agenda";
    }

    /**
     * Processa o formulário para agendar uma consulta em uma agenda disponível.
     */
    @PostMapping("/agendar/{id}")
    public String agendarConsulta(@PathVariable Long id, @Valid @ModelAttribute Consulta consulta, 
                                 BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (!agenda.isPresent() || !agenda.get().isDisponivel()) {
            redirectAttributes.addFlashAttribute("erro", "Agenda não disponível para agendamento!");
            return "redirect:/agenda";
        }

        if (result.hasErrors()) {
            model.addAttribute("agenda", agenda.get());
            model.addAttribute("pacientes", pacienteService.listarTodos());
            return "agenda/agendar";
        }

        try {
            agendaService.agendarConsulta(agenda.get(), consulta);
            redirectAttributes.addFlashAttribute("mensagem", "Consulta agendada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }

        return "redirect:/agenda";
    }

    /**
     * Cancela uma agenda, alterando seu status para CANCELADO.
     */
    @GetMapping("/cancelar/{id}")
    public String cancelarAgenda(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            agendaService.cancelar(id);
            redirectAttributes.addFlashAttribute("mensagem", "Agenda cancelada com sucesso!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/agenda";
    }

    /**
     * Exibe os detalhes de uma agenda específica.
     */
    @GetMapping("/{id}")
    public String visualizarAgenda(@PathVariable Long id, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (agenda.isPresent()) {
            model.addAttribute("agenda", agenda.get());
            return "agenda/visualizar";
        }
        return "redirect:/agenda";
    }
    
    /**
     * Exibe o formulário para editar uma agenda existente.
     */
    @GetMapping("/editar/{id}")
    public String formEditarAgenda(@PathVariable Long id, Model model) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (agenda.isPresent() && agenda.get().isDisponivel()) {
            model.addAttribute("agenda", agenda.get());
            model.addAttribute("medicos", medicoService.listarTodos());
            return "agenda/form";
        }
        return "redirect:/agenda";
    }
    
    /**
     * Gera uma consulta a partir de uma agenda agendada.
     * Salva a consulta no banco de dados.
     */
    @GetMapping("/gerar-consulta/{id}")
    public String gerarConsulta(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<Agenda> agenda = agendaService.buscarPorId(id);
        if (agenda.isPresent() && agenda.get().getStatus() == StatusAgenda.AGENDADO) {
            try {
                Consulta consulta = agendaService.gerarConsulta(agenda.get());


                    redirectAttributes.addFlashAttribute("mensagem", "Consulta gerada com sucesso!");
                    return "redirect:/consultas/" + consulta.getId();

            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("erro", "Erro ao gerar consulta: " + e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("erro", "Agenda não encontrada ou não está agendada.");
        }
        return "redirect:/agenda";
    }
}