package br.edu.ifto.consultorio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

/**
 * Classe que representa uma consulta médica no sistema de consultório.
 * Armazena informações sobre o agendamento, incluindo data, valor, observações,
 * além dos relacionamentos com o paciente e o médico envolvidos.
 * 
 * @Entity indica que esta classe é uma entidade JPA mapeada para uma tabela no banco de dados.
 */
@Entity
@Table(uniqueConstraints = {
    @UniqueConstraint(columnNames = {"data", "medico_id"}, name = "uk_consulta_data_medico"),
    @UniqueConstraint(columnNames = {"agenda_id"}, name = "uk_consulta_agenda")
})
public class Consulta {

    /**
     * Identificador único da consulta.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Data e hora agendadas para a consulta.
     */
    @NotNull(message = "A data da consulta é obrigatória")
    @Future(message = "A data da consulta deve ser no futuro")
    private LocalDateTime data;
    
    /**
     * Valor monetário cobrado pela consulta.
     */
    @NotNull(message = "O valor da consulta é obrigatório")
    @DecimalMin(value = "0.01", message = "O valor da consulta deve ser maior que zero")
    private double valor;
    
    /**
     * Observações adicionais sobre a consulta, como sintomas, diagnósticos ou recomendações.
     */
    @Size(max = 500, message = "A observação não pode ter mais de 500 caracteres")
    private String observacao;

    /**
     * Paciente associado a esta consulta.
     * Relacionamento muitos-para-um com a entidade Paciente.
     */
    @NotNull(message = "O paciente é obrigatório")
    @ManyToOne
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    /**
     * Médico responsável por esta consulta.
     * Relacionamento muitos-para-um com a entidade Medico.
     */
    @NotNull(message = "O médico é obrigatório")
    @ManyToOne
    @JoinColumn(name = "medico_id")
    private Medico medico;
    
    /**
     * Agenda associada a esta consulta.
     * Relacionamento um-para-um com a entidade Agenda.
     */
    @OneToOne
    @JoinColumn(name = "agenda_id")
    private Agenda agenda;

    /**
     * Construtor padrão, necessário para JPA.
     */
    public Consulta() {
    }

    /**
     * Construtor que inicializa uma consulta com todos os seus atributos.
     * 
     * @param data Data e hora da consulta
     * @param valor Valor monetário da consulta
     * @param observacao Observações sobre a consulta
     * @param paciente Paciente associado à consulta
     * @param medico Médico responsável pela consulta
     */
    public Consulta(LocalDateTime data, double valor, String observacao, Paciente paciente, Medico medico) {
        this.data = data;
        this.valor = valor;
        this.observacao = observacao;
        this.paciente = paciente;
        this.medico = medico;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getData() {
        return data;
    }

    public void setData(LocalDateTime data) {
        this.data = data;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Medico getMedico() {
        return medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }
    
    public Agenda getAgenda() {
        return agenda;
    }

    public void setAgenda(Agenda agenda) {
        this.agenda = agenda;
    }

    public String dados() {
        return "Data: " + data + ", Valor: " + valor + ", Observação: " + observacao;
    }
}