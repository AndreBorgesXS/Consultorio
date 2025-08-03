package br.edu.ifto.consultorio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Classe que representa uma agenda de disponibilidade de um médico no sistema de consultório.
 * Armazena informações sobre o período disponível, duração da consulta e status.
 * 
 * @Entity indica que esta classe é uma entidade JPA mapeada para uma tabela no banco de dados.
 */
@Entity
@Table(uniqueConstraints = {
    @UniqueConstraint(columnNames = {"dataHoraInicio", "medico_id"}, name = "uk_agenda_data_medico")
})
public class Agenda {

    /**
     * Identificador único da agenda.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Data e hora de início da disponibilidade.
     */
    @NotNull(message = "A data e hora de início são obrigatórias")
    @Future(message = "A data de início deve ser no futuro")
    private LocalDateTime dataHoraInicio;

    /**
     * Data e hora de fim da disponibilidade.
     */
    @NotNull(message = "A data e hora de fim são obrigatórias")
    @Future(message = "A data de fim deve ser no futuro")
    private LocalDateTime dataHoraFim;

    /**
     * Duração da consulta em minutos (30 ou 60).
     */
    @NotNull(message = "A duração da consulta é obrigatória")
    @Min(value = 30, message = "A duração mínima da consulta é de 30 minutos")
    @Max(value = 60, message = "A duração máxima da consulta é de 60 minutos")
    private Integer duracaoConsulta;

    /**
     * Status da agenda (DISPONIVEL, AGENDADO, CANCELADO).
     */
    @NotNull(message = "O status da agenda é obrigatório")
    @Enumerated(EnumType.STRING)
    private StatusAgenda status;

    /**
     * Médico associado a esta agenda.
     * Relacionamento muitos-para-um com a entidade Medico.
     */
    @NotNull(message = "O médico é obrigatório")
    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;

    /**
     * Consulta associada a esta agenda, se houver.
     * Relacionamento um-para-um com a entidade Consulta.
     */
    @OneToOne(mappedBy = "agenda", cascade = CascadeType.ALL)
    private Consulta consulta;
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;
    @Column
    private Double valor;

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }



    public Double getValor() {
        return valor;
    }
    public void setValor(Double valor) {
        this.valor = valor;
    }

    /**
     * Enum que representa os possíveis status de uma agenda.
     */
    public enum StatusAgenda {
        DISPONIVEL, AGENDADO, CANCELADO
    }

    /**
     * Construtor padrão, necessário para JPA.
     */
    public Agenda() {
    }

    /**
     * Construtor que inicializa uma agenda com todos os seus atributos principais.
     * 
     * @param dataHoraInicio Data e hora de início da disponibilidade
     * @param dataHoraFim Data e hora de fim da disponibilidade
     * @param duracaoConsulta Duração da consulta em minutos
     * @param medico Médico associado à agenda
     */
    public Agenda(LocalDateTime dataHoraInicio, LocalDateTime dataHoraFim, Integer duracaoConsulta, Medico medico) {
        this.dataHoraInicio = dataHoraInicio;
        this.dataHoraFim = dataHoraFim;
        this.duracaoConsulta = duracaoConsulta;
        this.medico = medico;
        this.status = StatusAgenda.DISPONIVEL;
    }

    /**
     * Verifica se a data é um final de semana (sábado ou domingo).
     * 
     * @param data Data a ser verificada
     * @return true se for final de semana, false caso contrário
     */
    public static boolean isFinDeSemana(LocalDate data) {
        DayOfWeek diaDaSemana = data.getDayOfWeek();
        return diaDaSemana == DayOfWeek.SATURDAY || diaDaSemana == DayOfWeek.SUNDAY;
    }

    /**
     * Verifica se o horário está dentro do horário de funcionamento (8h às 18h).
     * 
     * @param hora Hora a ser verificada
     * @return true se estiver dentro do horário de funcionamento, false caso contrário
     */
    public static boolean isDentroHorarioFuncionamento(LocalTime hora) {
        return !hora.isBefore(LocalTime.of(8, 0)) && !hora.isAfter(LocalTime.of(18, 0));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataHoraInicio() {
        return dataHoraInicio;
    }

    public void setDataHoraInicio(LocalDateTime dataHoraInicio) {
        this.dataHoraInicio = dataHoraInicio;
    }

    public LocalDateTime getDataHoraFim() {
        return dataHoraFim;
    }

    public void setDataHoraFim(LocalDateTime dataHoraFim) {
        this.dataHoraFim = dataHoraFim;
    }

    public Integer getDuracaoConsulta() {
        return duracaoConsulta;
    }

    public void setDuracaoConsulta(Integer duracaoConsulta) {
        this.duracaoConsulta = duracaoConsulta;
    }

    public StatusAgenda getStatus() {
        return status;
    }

    public void setStatus(StatusAgenda status) {
        this.status = status;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Consulta getConsulta() {
        return consulta;
    }

    public void setConsulta(Consulta consulta) {
        this.consulta = consulta;
    }

    /**
     * Verifica se esta agenda está disponível para agendamento.
     * Agendas com status DISPONIVEL ou CANCELADO são consideradas disponíveis.
     * 
     * @return true se estiver disponível, false caso contrário
     */
    public boolean isDisponivel() {
        return status == StatusAgenda.DISPONIVEL || status == StatusAgenda.CANCELADO;
    }

    /**
     * Cancela esta agenda, alterando seu status para CANCELADO.
     * Se houver uma consulta associada, ela será desvinculada.
     */
    public void cancelar() {
        this.status = StatusAgenda.CANCELADO;
        if (this.consulta != null) {
            this.consulta.setAgenda(null);
            this.consulta = null;
        }
    }

    /**
     * Agenda uma consulta nesta agenda, alterando seu status para AGENDADO.
     * 
     * @param consulta Consulta a ser agendada
     * @throws IllegalStateException se a agenda não estiver disponível
     */
    public void agendar(Consulta consulta) {
        if (!isDisponivel()) {
            throw new IllegalStateException("Esta agenda não está disponível para agendamento");
        }
        this.status = StatusAgenda.AGENDADO;
        this.consulta = consulta;
        consulta.setAgenda(this);
    }
}