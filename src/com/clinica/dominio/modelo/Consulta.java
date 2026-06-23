package com.clinica.dominio.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;

public class Consulta {
    private Long id;
    private final Animal animal;
    private final Veterinario veterinario;
    private final LocalDate data;
    private final LocalTime hora;
    private final TipoConsulta tipo;
    private SituacaoConsulta situacao;
    private String observacoes;

    public Consulta(Long id, Animal animal, Veterinario veterinario, LocalDate data, LocalTime hora,
            TipoConsulta tipo) {
        this(id, animal, veterinario, data, hora, tipo, SituacaoConsulta.AGENDADA, "");
    }

    public Consulta(Long id, Animal animal, Veterinario veterinario, LocalDate data, LocalTime hora,
            TipoConsulta tipo, SituacaoConsulta situacao, String observacoes) {
        this.id = id;
        this.animal = Objects.requireNonNull(animal, "Animal e obrigatorio.");
        this.veterinario = Objects.requireNonNull(veterinario, "Veterinario e obrigatorio.");
        this.data = Objects.requireNonNull(data, "Data e obrigatoria.");
        this.hora = Objects.requireNonNull(hora, "Hora e obrigatoria.");
        this.tipo = Objects.requireNonNull(tipo, "Tipo de consulta e obrigatorio.");
        this.situacao = situacao == null ? SituacaoConsulta.AGENDADA : situacao;
        this.observacoes = observacoes == null ? "" : observacoes;
    }

    public void realizar(String observacoes) {
        if (this.situacao != SituacaoConsulta.AGENDADA) {
            throw new IllegalStateException(
                    "Apenas consultas AGENDADAS podem ser realizadas. Situacao atual: " + this.situacao);
        }

        this.situacao = SituacaoConsulta.REALIZADA;
        this.observacoes = observacoes;
    }

    public void cancelar() {
        if (this.situacao != SituacaoConsulta.AGENDADA && this.situacao != SituacaoConsulta.REALIZADA) {
            throw new IllegalStateException(
                    "Apenas consultas AGENDADAS ou REALIZADAS podem ser canceladas. Situacao atual: "
                            + this.situacao);
        }

        this.situacao = SituacaoConsulta.CANCELADA;
    }

    public LocalDateTime getDataHora() {
        return LocalDateTime.of(data, hora);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public Veterinario getVeterinario() {
        return veterinario;
    }

    public LocalDate getData() {
        return data;
    }

    public LocalTime getHora() {
        return hora;
    }

    public TipoConsulta getTipo() {
        return tipo;
    }

    public SituacaoConsulta getSituacao() {
        return situacao;
    }

    public String getObservacoes() {
        return observacoes;
    }
}
