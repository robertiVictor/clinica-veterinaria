package com.clinica.apresentacao;

import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.modelo.TipoConsulta;
import com.clinica.dominio.modelo.Veterinario;
import com.clinica.dominio.porta.entrada.PortaAgendaConsulta;
import com.clinica.dominio.porta.saida.PortaAnimalRepositorio;
import com.clinica.dominio.porta.saida.PortaConsultaRepositorio;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;
import com.clinica.dominio.porta.saida.PortaVeterinarioRepositorio;
import com.clinica.dominio.servico.ServicoAgendaConsulta;
import com.clinica.infraestrutura.adaptador.notificacao.NotificacaoConsole;
import com.clinica.infraestrutura.adaptador.notificacao.NotificacaoCsv;
import com.clinica.infraestrutura.adaptador.persistencia.AnimalRepositorioMemoria;
import com.clinica.infraestrutura.adaptador.persistencia.ConsultaRepositorioMemoria;
import com.clinica.infraestrutura.adaptador.persistencia.VeterinarioRepositorioMemoria;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Main {
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        PortaAnimalRepositorio animais = new AnimalRepositorioMemoria();
        PortaVeterinarioRepositorio vets = new VeterinarioRepositorioMemoria();
        PortaConsultaRepositorio consultas = new ConsultaRepositorioMemoria();

        Animal thor = new Animal(null, "Thor", "Cachorro", "Golden Retriever",
                LocalDate.now().minusYears(4).minusMonths(2), "Joao Silva");
        Animal luna = new Animal(null, "Luna", "Gato", "Siamese",
                LocalDate.now().minusYears(2).minusMonths(8), "Maria Souza");
        animais.salvar(thor);
        animais.salvar(luna);
        System.out.println("Animais cadastrados: " + thor.getNome() + " e " + luna.getNome());

        Veterinario draBeatriz = new Veterinario(null, "Dra. Beatriz", "CRMV-GO 12345", "Clinica Geral");
        Veterinario drMarcos = new Veterinario(null, "Dr. Marcos", "CRMV-GO 98765", "Emergencia");
        vets.salvar(draBeatriz);
        vets.salvar(drMarcos);
        System.out.println("Veterinarios cadastrados: " + draBeatriz.getNome() + " e " + drMarcos.getNome());

        PortaNotificacaoTutor notifConsole = new NotificacaoConsole();
        PortaAgendaConsulta agendaConsole = new ServicoAgendaConsulta(animais, vets, consultas, notifConsole);

        Consulta consultaRotina = agendaConsole.agendarConsulta(
                thor.getId(),
                draBeatriz.getId(),
                LocalDate.now().plusDays(7),
                LocalTime.of(14, 30),
                TipoConsulta.ROTINA);

        PortaNotificacaoTutor notifCsv = new NotificacaoCsv("notificacoes.csv");
        PortaAgendaConsulta agendaCsv = new ServicoAgendaConsulta(animais, vets, consultas, notifCsv);

        Consulta consultaEmergencia = agendaCsv.agendarConsulta(
                luna.getId(),
                drMarcos.getId(),
                LocalDate.now().plusDays(8),
                LocalTime.of(9, 15),
                TipoConsulta.EMERGENCIA);
        System.out.println("[CSV] Agendamento de emergencia registrado em notificacoes.csv");

        Consulta consultaRealizada = agendaConsole.realizarConsulta(
                consultaRotina.getId(),
                "Exame de rotina sem alteracoes.");
        System.out.println("[CONSULTA REALIZADA] Animal: " + consultaRealizada.getAnimal().getNome()
                + " | Obs.: " + consultaRealizada.getObservacoes());

        agendaConsole.cancelarConsulta(consultaEmergencia.getId());
        System.out.println("[VERIFICACAO] " + drMarcos.getNome() + " disponivel: " + drMarcos.estaDisponivel());

        imprimirHistorico("Historico de " + thor.getNome(), agendaConsole.obterHistoricoAnimal(thor.getId()));
        imprimirHistorico("Agenda de " + draBeatriz.getNome(), agendaConsole.obterAgendaVeterinario(draBeatriz.getId()));
    }

    private static void imprimirHistorico(String titulo, List<Consulta> consultas) {
        System.out.println("=== " + titulo + " ===");
        if (consultas.isEmpty()) {
            System.out.println(" Nenhuma consulta encontrada.");
            return;
        }

        for (Consulta consulta : consultas) {
            System.out.println(" Consulta #" + consulta.getId()
                    + " - " + consulta.getData().format(DATA)
                    + " " + consulta.getHora().format(HORA)
                    + " | " + consulta.getTipo()
                    + " | " + consulta.getSituacao());
        }
    }
}
