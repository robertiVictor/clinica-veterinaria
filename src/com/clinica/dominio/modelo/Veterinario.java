package com.clinica.dominio.modelo;

import com.clinica.dominio.excecao.VeterinarioIndisponivelException;

public class Veterinario {
    public enum Situacao {
        DISPONIVEL,
        OCUPADO
    }

    private Long id;
    private final String nome;
    private final String crmv;
    private final String especialidade;
    private Situacao situacao;

    public Veterinario(Long id, String nome, String crmv, String especialidade) {
        this(id, nome, crmv, especialidade, Situacao.DISPONIVEL);
    }

    public Veterinario(Long id, String nome, String crmv, String especialidade, Situacao situacao) {
        validarObrigatorio(nome, "Nome");
        validarObrigatorio(crmv, "CRMV");
        validarObrigatorio(especialidade, "Especialidade");

        this.id = id;
        this.nome = nome;
        this.crmv = crmv;
        this.especialidade = especialidade;
        this.situacao = situacao == null ? Situacao.DISPONIVEL : situacao;
    }

    public boolean estaDisponivel() {
        return situacao == Situacao.DISPONIVEL;
    }

    public void ocupar() {
        if (!estaDisponivel()) {
            throw new VeterinarioIndisponivelException(
                    "Veterinario " + nome + " nao esta disponivel. Situacao atual: " + situacao);
        }

        this.situacao = Situacao.OCUPADO;
    }

    public void liberar() {
        this.situacao = Situacao.DISPONIVEL;
    }

    private static void validarObrigatorio(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " nao pode ser nulo ou vazio.");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public String getCrmv() {
        return crmv;
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public Situacao getSituacao() {
        return situacao;
    }

    @Override
    public String toString() {
        return nome + " (" + especialidade + ")";
    }
}
