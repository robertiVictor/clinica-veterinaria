package com.clinica.test;

import com.clinica.dominio.excecao.AnimalNaoEncontradoException;
import com.clinica.dominio.excecao.VeterinarioIndisponivelException;
import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.modelo.SituacaoConsulta;
import com.clinica.dominio.modelo.TipoConsulta;
import com.clinica.dominio.modelo.Veterinario;
import com.clinica.dominio.porta.entrada.PortaAgendaConsulta;
import com.clinica.dominio.porta.saida.PortaAnimalRepositorio;
import com.clinica.dominio.porta.saida.PortaConsultaRepositorio;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;
import com.clinica.dominio.porta.saida.PortaVeterinarioRepositorio;
import com.clinica.dominio.servico.ServicoAgendaConsulta;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class TestesDominio {
    public static void main(String[] args) {
        agendamentoBemSucedido();
        veterinarioIndisponivel();
        animalNaoEncontrado();
        transicaoInvalida();
        cancelamentoLiberaVeterinario();

        System.out.println("[PASSOU] Todos os testes de dominio com fakes.");
    }

    private static void agendamentoBemSucedido() {
        FakeAnimalRepositorio animais = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vets = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultas = new FakeConsultaRepositorio();
        FakeNotificacao notificacao = new FakeNotificacao();

        Animal animal = new Animal(1L, "Rex", "Cachorro", "Labrador", LocalDate.now().minusYears(5), "Ana");
        Veterinario vet = new Veterinario(1L, "Dr. Marcos", "CRMV 1", "Clinica Geral");
        animais.salvar(animal);
        vets.salvar(vet);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animais, vets, consultas, notificacao);
        Consulta consulta = agenda.agendarConsulta(1L, 1L, LocalDate.now().plusDays(1),
                LocalTime.of(10, 0), TipoConsulta.ROTINA);

        assert consulta.getSituacao() == SituacaoConsulta.AGENDADA : "Consulta deveria estar AGENDADA.";
        assert !vet.estaDisponivel() : "Veterinario deveria estar OCUPADO.";
        assert notificacao.agendamentos == 1 : "Notificacao de agendamento deveria ter sido enviada.";
    }

    private static void veterinarioIndisponivel() {
        FakeAnimalRepositorio animais = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vets = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultas = new FakeConsultaRepositorio();

        animais.salvar(new Animal(1L, "Rex", "Cachorro", "Labrador", LocalDate.now().minusYears(5), "Ana"));
        Veterinario vet = new Veterinario(1L, "Dr. Marcos", "CRMV 1", "Clinica Geral");
        vet.ocupar();
        vets.salvar(vet);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animais, vets, consultas, new FakeNotificacao());

        try {
            agenda.agendarConsulta(1L, 1L, LocalDate.now().plusDays(1), LocalTime.of(10, 0),
                    TipoConsulta.ROTINA);
            assert false : "Deveria lancar VeterinarioIndisponivelException.";
        } catch (VeterinarioIndisponivelException e) {
            assert e.getMessage().contains("indisponivel");
        }
    }

    private static void animalNaoEncontrado() {
        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(
                new FakeAnimalRepositorio(),
                new FakeVeterinarioRepositorio(),
                new FakeConsultaRepositorio(),
                new FakeNotificacao());

        try {
            agenda.agendarConsulta(99L, 1L, LocalDate.now().plusDays(1), LocalTime.of(10, 0),
                    TipoConsulta.ROTINA);
            assert false : "Deveria lancar AnimalNaoEncontradoException.";
        } catch (AnimalNaoEncontradoException e) {
            assert e.getMessage().contains("Animal nao encontrado");
        }
    }

    private static void transicaoInvalida() {
        Animal animal = new Animal(1L, "Rex", "Cachorro", "Labrador", LocalDate.now().minusYears(5), "Ana");
        Veterinario vet = new Veterinario(1L, "Dr. Marcos", "CRMV 1", "Clinica Geral");
        Consulta consulta = new Consulta(1L, animal, vet, LocalDate.now().plusDays(1), LocalTime.of(10, 0),
                TipoConsulta.ROTINA);

        consulta.cancelar();

        try {
            consulta.realizar("Tentativa invalida");
            assert false : "Deveria lancar IllegalStateException.";
        } catch (IllegalStateException e) {
            assert e.getMessage().contains("AGENDADAS");
        }
    }

    private static void cancelamentoLiberaVeterinario() {
        FakeAnimalRepositorio animais = new FakeAnimalRepositorio();
        FakeVeterinarioRepositorio vets = new FakeVeterinarioRepositorio();
        FakeConsultaRepositorio consultas = new FakeConsultaRepositorio();

        Animal animal = new Animal(1L, "Luna", "Gato", "Siamese", LocalDate.now().minusYears(2), "Maria");
        Veterinario vet = new Veterinario(1L, "Dra. Beatriz", "CRMV 2", "Emergencia");
        animais.salvar(animal);
        vets.salvar(vet);

        PortaAgendaConsulta agenda = new ServicoAgendaConsulta(animais, vets, consultas, new FakeNotificacao());
        Consulta consulta = agenda.agendarConsulta(1L, 1L, LocalDate.now().plusDays(1),
                LocalTime.of(11, 0), TipoConsulta.EMERGENCIA);

        agenda.cancelarConsulta(consulta.getId());

        assert vet.estaDisponivel() : "Veterinario deveria estar disponivel apos cancelamento.";
    }

    private static class FakeAnimalRepositorio implements PortaAnimalRepositorio {
        private final Map<Long, Animal> store = new HashMap<>();

        @Override
        public void salvar(Animal animal) {
            store.put(animal.getId(), animal);
        }

        @Override
        public Optional<Animal> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Animal> listarPorTutor(String tutor) {
            return store.values().stream()
                    .filter(animal -> animal.getTutor().equalsIgnoreCase(tutor))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Animal> listarTodos() {
            return new ArrayList<>(store.values());
        }

        @Override
        public void remover(Long id) {
            store.remove(id);
        }
    }

    private static class FakeVeterinarioRepositorio implements PortaVeterinarioRepositorio {
        private final Map<Long, Veterinario> store = new HashMap<>();

        @Override
        public void salvar(Veterinario vet) {
            store.put(vet.getId(), vet);
        }

        @Override
        public Optional<Veterinario> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Veterinario> buscarDisponiveis() {
            return store.values().stream()
                    .filter(Veterinario::estaDisponivel)
                    .collect(Collectors.toList());
        }

        @Override
        public List<Veterinario> buscarPorEspecialidade(String especialidade) {
            return store.values().stream()
                    .filter(vet -> vet.getEspecialidade().equalsIgnoreCase(especialidade))
                    .collect(Collectors.toList());
        }
    }

    private static class FakeConsultaRepositorio implements PortaConsultaRepositorio {
        private final Map<Long, Consulta> store = new HashMap<>();
        private long proximoId = 1L;

        @Override
        public void salvar(Consulta consulta) {
            if (consulta.getId() == null) {
                consulta.setId(proximoId++);
            }
            store.put(consulta.getId(), consulta);
        }

        @Override
        public Optional<Consulta> buscarPorId(Long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Consulta> buscarPorAnimal(Long animalId) {
            return store.values().stream()
                    .filter(consulta -> Objects.equals(consulta.getAnimal().getId(), animalId))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Consulta> buscarPorVeterinario(Long vetId) {
            return store.values().stream()
                    .filter(consulta -> Objects.equals(consulta.getVeterinario().getId(), vetId))
                    .collect(Collectors.toList());
        }

        @Override
        public List<Consulta> listarAgendadas() {
            return store.values().stream()
                    .filter(consulta -> consulta.getSituacao() == SituacaoConsulta.AGENDADA)
                    .collect(Collectors.toList());
        }
    }

    private static class FakeNotificacao implements PortaNotificacaoTutor {
        private int agendamentos;
        private int cancelamentos;

        @Override
        public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
            agendamentos++;
        }

        @Override
        public void notificarCancelamento(String tutor, Animal animal, String motivo) {
            cancelamentos++;
        }
    }
}
