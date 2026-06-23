package com.clinica.infraestrutura.adaptador.notificacao;

import com.clinica.dominio.modelo.Animal;
import com.clinica.dominio.modelo.Consulta;
import com.clinica.dominio.porta.saida.PortaNotificacaoTutor;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class NotificacaoCsv implements PortaNotificacaoTutor {
    private final File arquivo;

    public NotificacaoCsv(String caminhoArquivo) {
        this.arquivo = new File(caminhoArquivo);
        criarCabecalhoSeNecessario();
    }

    @Override
    public void notificarAgendamento(String tutor, Animal animal, Consulta consulta) {
        escreverLinha(
                LocalDateTime.now().toString(),
                "AGENDAMENTO",
                tutor,
                animal.getNome(),
                consulta.getVeterinario().getNome(),
                consulta.getDataHora().toString());
    }

    @Override
    public void notificarCancelamento(String tutor, Animal animal, String motivo) {
        escreverLinha(
                LocalDateTime.now().toString(),
                "CANCELAMENTO",
                tutor,
                animal.getNome(),
                "",
                motivo);
    }

    private void criarCabecalhoSeNecessario() {
        if (arquivo.exists() && arquivo.length() > 0) {
            return;
        }

        escreverTexto("timestamp,tipo_evento,tutor,animal,veterinario,data_consulta\n");
    }

    private void escreverLinha(String timestamp, String tipoEvento, String tutor, String animal,
            String veterinario, String dataConsulta) {
        escreverTexto(String.join(",",
                escapar(timestamp),
                escapar(tipoEvento),
                escapar(tutor),
                escapar(animal),
                escapar(veterinario),
                escapar(dataConsulta)) + "\n");
    }

    private void escreverTexto(String texto) {
        try (FileWriter writer = new FileWriter(arquivo, true)) {
            writer.write(texto);
        } catch (IOException e) {
            throw new RuntimeException("Nao foi possivel registrar notificacao CSV.", e);
        }
    }

    private String escapar(String valor) {
        String seguro = valor == null ? "" : valor;
        if (seguro.contains(",") || seguro.contains("\"") || seguro.contains("\n")) {
            return "\"" + seguro.replace("\"", "\"\"") + "\"";
        }
        return seguro;
    }
}
