package br.edu.ifto.consultorio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa um médico no sistema de consultório médico.
 * Armazena informações básicas do médico e mantém uma lista de suas consultas realizadas.
 * Estende a classe Pessoa utilizando a estratégia de herança JOINED.
 * 
 * @Entity indica que esta classe é uma entidade JPA mapeada para uma tabela no banco de dados.
 */
@Entity
@Table(name = "medico")
@PrimaryKeyJoinColumn(name = "id_pessoa")
public class Medico extends Pessoa{

    @NotBlank(message = "A especialidade é obrigatória")
    private String especialidade;
    
    /**
     * Número do CRM (Conselho Regional de Medicina) do médico.
     */
    @NotBlank(message = "O CRM é obrigatório")
    @Pattern(regexp = "^\\d{4,6}(-[A-Z]{2})?$", message = "Formato de CRM inválido. Use o formato 123456 ou 123456-UF")
    private String crm;

    /**
     * Lista de consultas associadas a este médico.
     * Relacionamento um-para-muitos com a entidade Consulta.
     * O cascade ALL permite que operações realizadas no médico sejam propagadas para suas consultas.
     */
    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL)
    private List<Consulta> consultas = new ArrayList<>();
    
    /**
     * Lista de agendas associadas a este médico.
     * Relacionamento um-para-muitos com a entidade Agenda.
     * O cascade ALL permite que operações realizadas no médico sejam propagadas para suas agendas.
     */
    @OneToMany(mappedBy = "medico", cascade = CascadeType.ALL)
    private List<Agenda> agendas = new ArrayList<>();

    /**
     * Construtor padrão, necessário para JPA.
     */
    public Medico() {
    }

    /**
     * Construtor que inicializa um médico com nome e CRM.
     * 
     * @param nome Nome do médico
     * @param crm Número do CRM do médico
     */
    public Medico(String nome, String crm, String especialidade) {
        setNome(nome);
        this.crm = crm;
        this.especialidade = especialidade;
    }

    // Os métodos getId, setId, getNome e setNome são herdados da classe Pessoa

    public String getCrm() {
        return crm;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    public List<Consulta> getConsultas() {
        return consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }
    
    public List<Agenda> getAgendas() {
        return agendas;
    }

    public void setAgendas(List<Agenda> agendas) {
        this.agendas = agendas;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
    
    /**
     * Adiciona uma agenda à lista de agendas do médico.
     * 
     * @param agenda Agenda a ser adicionada
     */
    public void adicionarAgenda(Agenda agenda) {
        this.agendas.add(agenda);
        agenda.setMedico(this);
    }

    public String dados() {
        return "Nome: " + getNome() + ", CRM: " + crm;
    }
}