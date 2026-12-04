package sga.model;

import sga.util.Validador;

/**
 * Classe abstrata com os dados comuns de Aluno e Professor.
 * Encapsulamento: atributos privados e setters que validam.
 * Polimorfismo: cada subclasse implementa getIdentificacao() do seu jeito.
 */
public abstract class Pessoa {

    private String nome;
    private String cpf;
    private String email;

    protected Pessoa(String nome, String cpf, String email) {
        setNome(nome);
        setCpf(cpf);
        setEmail(email);
    }

    /** RA para aluno; titulação + nome para professor. */
    public abstract String getIdentificacao();

    public final String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Nome é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public final String getCpf() {
        return cpf;
    }

    /** Aceita com ou sem pontuação; guarda só os 11 dígitos. */
    public final void setCpf(String cpf) {
        if (!Validador.cpfValido(cpf)) {
            throw new IllegalArgumentException("CPF inválido: " + cpf);
        }
        this.cpf = Validador.somenteDigitos(cpf);
    }

    public final String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (!Validador.emailValido(email)) {
            throw new IllegalArgumentException("E-mail inválido: " + email);
        }
        this.email = email.trim();
    }

    @Override
    public String toString() {
        return getIdentificacao() + " - " + nome;
    }
}
