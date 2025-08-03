package br.edu.ifto.consultorio.model;

import jakarta.persistence.*;
import br.edu.ifto.consultorio.model.Pessoa;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa um paciente no sistema de consultório médico.
 * Armazena informações básicas do paciente e mantém uma lista de suas consultas.
 * Estende a classe Pessoa utilizando a estratégia de herança JOINED.
 * 
 * @Entity indica que esta classe é uma entidade JPA mapeada para uma tabela no banco de dados.
 */
@Entity
@Table(name = "paciente")
@PrimaryKeyJoinColumn(name = "id_pessoa")
public class Paciente extends Pessoa{

    @OneToOne
    @JoinColumn(name = "usuario_id", referencedColumnName = "id")
    private Usuario usuario;
    
    /**
     * Número de telefone para contato com o paciente.
     */
    @NotBlank(message = "O telefone é obrigatório")
    @Pattern(regexp = "^\\(\\d{2}\\)\\s\\d{4,5}-\\d{4}$", message = "Formato de telefone inválido. Use o formato (99) 99999-9999")
    private String telefone;

    /**
     * Lista de consultas associadas a este paciente.
     * Relacionamento um-para-muitos com a entidade Consulta.
     * O cascade ALL permite que operações realizadas no paciente sejam propagadas para suas consultas.
     */
    @OneToMany(mappedBy = "paciente", cascade = CascadeType.ALL)
    private List<Consulta> consultas = new ArrayList<>();

    /**
     * Construtor padrão, necessário para JPA.
     */
    public Paciente() {
    }

    /**
     * Construtor que inicializa um paciente com nome e telefone.
     * 
     * @param nome Nome do paciente
     * @param telefone Telefone do paciente
     */
    public Paciente(String nome, String telefone) {
        setNome(nome);
        this.telefone = telefone;
    }

    // Os métodos getId, setId, getNome e setNome são herdados da classe Pessoa

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public List<Consulta> getConsultas() {
        return consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public String dados() {
        return "Nome: " + getNome() + ", Telefone: " + telefone;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}