package br.edu.consultorio;

import br.edu.consultorio.dao.ConsultaDAO;
import br.edu.consultorio.dao.MedicoDAO;
import br.edu.consultorio.dao.PacienteDAO;
import br.edu.consultorio.dao.PagamentoDAO;
import br.edu.consultorio.model.Consulta;
import br.edu.consultorio.model.Medico;
import br.edu.consultorio.model.Paciente;
import br.edu.consultorio.model.Pagamento;
import br.edu.consultorio.model.Pessoa;
import br.edu.consultorio.service.SistemaAgendamento;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        SistemaAgendamento sistemaAgendamento = new SistemaAgendamento();
        PacienteDAO pacienteDAO = new PacienteDAO();
        MedicoDAO medicoDAO = new MedicoDAO();
        ConsultaDAO consultaDAO = new ConsultaDAO();
        PagamentoDAO pagamentoDAO = new PagamentoDAO();

        try (Scanner scanner = new Scanner(System.in)) {
            Pessoa usuarioLogado = null;

            // 1. Pré-login: permite cadastrar caso ainda não tenha usuário no banco
            while (usuarioLogado == null) {
                System.out.println("\n=== ACESSO AO CONSULTÓRIO ===");
                System.out.println("1 - Fazer login");
                System.out.println("2 - Cadastrar novo Paciente");
                System.out.println("3 - Cadastrar novo Médico");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");

                String opcaoInicial = scanner.nextLine().trim();

                switch (opcaoInicial) {
                    case "1" -> {
                        System.out.print("CPF: ");
                        String cpf = scanner.nextLine().trim();
                        System.out.print("Senha: ");
                        String senha = scanner.nextLine();

                        usuarioLogado = sistemaAgendamento.autenticar(cpf, senha);
                        if (usuarioLogado == null) {
                            System.out.println("CPF ou senha inválidos. Tente novamente.");
                        }
                    }
                    case "2" -> cadastrarPaciente(scanner, pacienteDAO);
                    case "3" -> cadastrarMedico(scanner, medicoDAO);
                    case "0" -> {
                        System.out.println("Encerrando o sistema...");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            }

            // Saudação conforme o tipo de Pessoa autenticado
            if (usuarioLogado instanceof Medico medico) {
                System.out.printf("%nBem-vindo(a), Dr(a). %s! (Especialidade: %s)%n",
                    medico.getNome(), medico.getEspecialidade());
            } else if (usuarioLogado instanceof Paciente paciente) {
                System.out.printf("%nBem-vindo(a), %s!%n", paciente.getNome());
            } else {
                System.out.printf("%nBem-vindo(a), %s!%n", usuarioLogado.getNome());
            }

            // 2. Menu principal pós-login
            boolean rodando = true;
            while (rodando) {
                System.out.println("\n=== MENU PRINCIPAL ===");
                System.out.println("1 - Agendar consulta");
                System.out.println("2 - Listar consultas");
                System.out.println("3 - Cadastrar paciente");
                System.out.println("4 - Cadastrar médico");
                System.out.println("5 - Listar pacientes e médicos");
                System.out.println("6 - Registrar pagamento de consulta");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");

                String opcao = scanner.nextLine().trim();

                switch (opcao) {
                    case "1" -> agendarConsulta(scanner, pacienteDAO, medicoDAO, consultaDAO);
                    case "2" -> listarConsultas(consultaDAO);
                    case "3" -> cadastrarPaciente(scanner, pacienteDAO);
                    case "4" -> cadastrarMedico(scanner, medicoDAO);
                    case "5" -> listarPessoas(pacienteDAO, medicoDAO);
                    case "6" -> registrarPagamento(scanner, consultaDAO, pagamentoDAO);
                    case "0" -> {
                        rodando = false;
                        System.out.println("Saindo... Até logo!");
                    }
                    default -> System.out.println("Opção inválida. Escolha uma das opções do menu.");
                }
            }

        } catch (SQLException e) {
            System.err.println("Erro de banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void cadastrarPaciente(Scanner scanner, PacienteDAO pacienteDAO) throws SQLException {
        System.out.println("\n--- Cadastro de Paciente ---");
        System.out.print("Nome: ");
        String nome = scanner.nextLine().trim();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine().trim();
        System.out.print("Telefone: ");
        String telefone = scanner.nextLine().trim();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        System.out.print("Histórico médico: ");
        String historico = scanner.nextLine().trim();

        Paciente paciente = new Paciente(0, nome, cpf, telefone, senha, historico);
        Paciente salvo = pacienteDAO.salvar(paciente);
        System.out.println("Paciente cadastrado com sucesso! ID: " + salvo.getId());
    }

    private static void cadastrarMedico(Scanner scanner, MedicoDAO medicoDAO) throws SQLException {
        System.out.println("\n--- Cadastro de Médico ---");
        System.out.print("Nome: ");
        String nome = scanner.nextLine().trim();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine().trim();
        System.out.print("Telefone: ");
        String telefone = scanner.nextLine().trim();
        System.out.print("Senha: ");
        String senha = scanner.nextLine();
        System.out.print("CRM: ");
        String crm = scanner.nextLine().trim();
        System.out.print("Especialidade: ");
        String especialidade = scanner.nextLine().trim();

        Medico medico = new Medico(0, nome, cpf, telefone, senha, crm, especialidade);
        Medico salvo = medicoDAO.salvar(medico);
        System.out.println("Médico cadastrado com sucesso! ID: " + salvo.getId());
    }

    private static void agendarConsulta(
        Scanner scanner,
        PacienteDAO pacienteDAO,
        MedicoDAO medicoDAO,
        ConsultaDAO consultaDAO
    ) throws SQLException {
        System.out.println("\n--- Agendar Consulta ---");
        List<Paciente> pacientes = pacienteDAO.listarTodos();
        List<Medico> medicos = medicoDAO.listarTodos();

        if (pacientes.isEmpty() || medicos.isEmpty()) {
            System.out.println("É necessário ter pelo menos 1 paciente e 1 médico cadastrados.");
            return;
        }

        System.out.println("Pacientes disponíveis:");
        for (Paciente p : pacientes) {
            System.out.printf("  ID %d - %s (CPF: %s)%n", p.getId(), p.getNome(), p.getCpf());
        }
        System.out.print("Informe o ID do paciente: ");
        int idPaciente = Integer.parseInt(scanner.nextLine().trim());

        System.out.println("Médicos disponíveis:");
        for (Medico m : medicos) {
            System.out.printf("  ID %d - %s (%s)%n", m.getId(), m.getNome(), m.getEspecialidade());
        }
        System.out.print("Informe o ID do médico: ");
        int idMedico = Integer.parseInt(scanner.nextLine().trim());

        Paciente paciente = pacienteDAO.buscarPorId(idPaciente);
        Medico medico = medicoDAO.buscarPorId(idMedico);

        if (paciente == null || medico == null) {
            System.out.println("Paciente ou médico não encontrado.");
            return;
        }

        try {
            System.out.print("Data (AAAA-MM-DD, ex.: 2026-12-15): ");
            LocalDate data = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Horário (HH:MM, ex.: 14:30): ");
            LocalTime horario = LocalTime.parse(scanner.nextLine().trim());

            Consulta consulta = new Consulta(0, paciente, medico, data, horario);
            Consulta salva = consultaDAO.salvar(consulta);
            System.out.println("Consulta agendada com sucesso! ID: " + salva.getId());
        } catch (DateTimeParseException e) {
            System.out.println("Formato de data ou hora inválido. Use AAAA-MM-DD e HH:MM.");
        }
    }

    private static void listarConsultas(ConsultaDAO consultaDAO) throws SQLException {
        System.out.println("\n--- Consultas Cadastradas ---");
        List<Consulta> consultas = consultaDAO.listarTodas();
        if (consultas.isEmpty()) {
            System.out.println("Nenhuma consulta cadastrada.");
            return;
        }
        for (Consulta c : consultas) {
            System.out.printf(
                "ID: %d | Paciente: %s | Médico: %s | Data: %s | Hora: %s | Status: %s%n",
                c.getId(),
                c.getPaciente().getNome(),
                c.getMedico().getNome(),
                c.getData(),
                c.getHorario(),
                c.getStatus()
            );
        }
    }

    private static void listarPessoas(PacienteDAO pacienteDAO, MedicoDAO medicoDAO) throws SQLException {
        System.out.println("\n--- Pacientes ---");
        for (Paciente p : pacienteDAO.listarTodos()) {
            System.out.printf("ID: %d | Nome: %s | CPF: %s | Tel: %s%n",
                p.getId(), p.getNome(), p.getCpf(), p.getTelefone());
        }

        System.out.println("\n--- Médicos ---");
        for (Medico m : medicoDAO.listarTodos()) {
            System.out.printf("ID: %d | Nome: %s | CRM: %s | Especialidade: %s%n",
                m.getId(), m.getNome(), m.getCrm(), m.getEspecialidade());
        }
    }

    private static void registrarPagamento(
        Scanner scanner,
        ConsultaDAO consultaDAO,
        PagamentoDAO pagamentoDAO
    ) throws SQLException {
        listarConsultas(consultaDAO);
        System.out.print("\nInforme o ID da consulta para pagamento: ");
        int idConsulta = Integer.parseInt(scanner.nextLine().trim());

        Consulta consulta = consultaDAO.buscarPorId(idConsulta);
        if (consulta == null) {
            System.out.println("Consulta não encontrada.");
            return;
        }

        System.out.print("Valor da consulta (ex.: 250.00): ");
        double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        Pagamento pagamento = new Pagamento(0, valor);
        pagamento.processarPagamento();
        Pagamento salvo = pagamentoDAO.salvar(pagamento, consulta.getId());
        System.out.printf("Pagamento registrado!! ID: %d | Valor: R$ %.2f | Status: %s%n",
            salvo.getId(), salvo.getValor(), salvo.getStatus());
    }
}