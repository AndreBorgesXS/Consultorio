package br.edu.ifto.consultorio.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

/**
 * Classe abstrata que representa uma pessoa no sistema de consultório médico.
 * Serve como superclasse para Paciente e Médico através do mapeamento de herança.
 * 
 * @Entity indica que esta classe é uma entidade JPA mapeada para uma tabela no banco de dados.
 * @Inheritance define a estratégia de herança como JOINED, criando uma tabela para cada classe da hierarquia.
 */
@Entity
@Table(name = "tbpessoa")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Pessoa implements Serializable {

    /**
     * Identificador único da pessoa.
     * Gerado automaticamente pelo banco de dados.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nome completo da pessoa.
     */
    @NotBlank(message = "O nome é obrigatório")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
    @Column(nullable = false)
    private String nome;

    /**
     * Construtor padrão, necessário para JPA.
     */
    public Pessoa() {
    }

    /**
     * Construtor com parâmetros.
     * 
     * @param nome Nome completo da pessoa
     */
    public Pessoa(String nome) {
        this.nome = nome;
    }

    /**
     * Obtém o ID da pessoa.
     * 
     * @return ID da pessoa
     */
    public Long getId() {
        return id;
    }

    /**
     * Define o ID da pessoa.
     * 
     * @param id Novo ID da pessoa
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * Obtém o nome da pessoa.
     * 
     * @return Nome da pessoa
     */
    public String getNome() {
        return nome;
    }

    /**
     * Define o nome da pessoa.
     * 
     * @param nome Novo nome da pessoa
     */
    public void setNome(String nome) {
        this.nome = nome;
    }
}