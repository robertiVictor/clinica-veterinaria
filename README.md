# Sistema de Gerenciamento de Clinica Veterinaria

Projeto Java puro implementado com Arquitetura Hexagonal (Ports and Adapters).

## Estrutura

```text
src/com/clinica/
├── dominio/
│   ├── modelo/
│   ├── excecao/
│   ├── porta/
│   │   ├── entrada/
│   │   └── saida/
│   └── servico/
├── infraestrutura/
│   └── adaptador/
│       ├── persistencia/
│       └── notificacao/
└── apresentacao/
```

## Como compilar e executar

A partir da raiz do projeto:

```bash
cd src
find . -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out com.clinica.apresentacao.Main
```

No PowerShell do Windows:

```powershell
cd src
Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName } > sources.txt
javac -d out @sources.txt
java -cp out com.clinica.apresentacao.Main
```

## Testes opcionais com fakes

```bash
java -ea -cp out com.clinica.test.TestesDominio
```

## Decisoes arquiteturais

- O pacote `dominio` nao importa nenhuma classe de `infraestrutura` ou `apresentacao`.
- As entidades `Animal`, `Veterinario` e `Consulta` concentram regras de estado.
- `ServicoAgendaConsulta` implementa a porta de entrada `PortaAgendaConsulta`.
- O servico de dominio depende apenas de portas de saida, recebidas por construtor.
- Os repositorios de memoria e notificadores sao adaptadores externos e podem ser trocados sem alterar o dominio.

## Portas e adaptadores

- `PortaAnimalRepositorio` -> `AnimalRepositorioMemoria`
- `PortaVeterinarioRepositorio` -> `VeterinarioRepositorioMemoria`
- `PortaConsultaRepositorio` -> `ConsultaRepositorioMemoria`
- `PortaNotificacaoTutor` -> `NotificacaoConsole` e `NotificacaoCsv`
- `PortaAgendaConsulta` -> `ServicoAgendaConsulta`

## Fluxo demonstrado no Main

1. Cadastra dois animais.
2. Cadastra dois veterinarios.
3. Agenda consulta de rotina com notificacao no console.
4. Agenda consulta de emergencia com notificacao em CSV.
5. Realiza a primeira consulta.
6. Cancela a segunda consulta e libera o veterinario.
7. Exibe historico do animal.
8. Exibe agenda do veterinario.
