package com.clinica.dominio.modelo;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public class Animal {
    private Long id;
    private final String nome;
    private final String especie;
    private final String raca;
    private final LocalDate dataNascimento;
    private final String tutor;

    public Animal(Long id, String nome, String especie, String raca, LocalDate dataNascimento, String tutor) {
        validarObrigatorio(nome, "Nome");
        validarObrigatorio(especie, "Especie");
        validarObrigatorio(tutor, "Tutor");

        this.id = id;
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.dataNascimento = Objects.requireNonNull(dataNascimento, "Data de nascimento e obrigatoria.");
        this.tutor = tutor;
    }

    public int calcularIdadeEmAnos() {
        return Period.between(dataNascimento, LocalDate.now()).getYears();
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

    public String getEspecie() {
        return especie;
    }

    public String getRaca() {
        return raca;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public String getTutor() {
        return tutor;
    }

    @Override
    public String toString() {
        return nome + " (" + especie + ", " + raca + ")";
    }
}
