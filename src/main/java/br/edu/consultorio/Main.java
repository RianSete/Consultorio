package br.edu.consultorio;

import br.edu.consultorio.dao.ConsultaDAO;
import br.edu.consultorio.dao.MedicoDAO;
import br.edu.consultorio.dao.PacienteDAO;
import br.edu.consultorio.dao.PagamentoDAO;
import br.edu.consultorio.model.Admin;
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

            while (usuarioLogado == null) {
                System.out.println("\n=== ACESSO AO CONSULTÓRIO ===");
                System.out.println("1 - Fazer login");
                System.out.println("2 - Cadastrar novo Paciente");
                System.out.println("0 - Sair");
                System.out.print("Escolha uma opção: ");

                String opcaoInicial = scanner.nextLine().trim();

                switch (opcaoInicial) {
                    case "1" -> {
                        System.out.print("CPF / Usuário: ");
                        String cpf = scanner.nextLine().trim();
                        System.out.print("Senha: ");
                        String senha = scanner.nextLine();

                        usuarioLogado = sistemaAgendamento.autenticar(cpf, senha);
                        if (usuarioLogado == null) {
                            System.out.println("CPF/usuário ou senha inválidos. Tente novamente.");
                        }
                    }
                    case "2" -> cadastrarPaciente(scanner, pacienteDAO);
                    case "0" -> {
                        System.out.println("Encerrando o sistema...");
                        return;
                    }
                    default -> System.out.println("Opção inválida.");
                }
            }if (usuarioLogado instanceof Admin admin) {
                System.out.printf("%nBem-vindo(a), %s!%n", admin.getNome());
            } else if (usuarioLogado instanceof Medico medico) {
                System.out.printf("%nBem-vindo(a), Dr(a). %s! (Especialidade: %s)%n",
                    medico.getNome(), medico.getEspecialidade());
            } else if (usuarioLogado instanceof Paciente paciente) {
                System.out.printf("%nBem-vindo(a), %s!%n", paciente.getNome());
            } else {
                System.out.printf("%nBem-vindo(a), %s!%n", usuarioLogado.getNome());
            }

            boolean rodando = true;
            while (rodando) {
                System.out.println("\n=== MENU PRINCIPAL ===");

                if (usuarioLogado instanceof Admin) {
                    System.out.println("1 - Agendar consulta");
                    System.out.println("2 - Listar consultas");
                    System.out.println("3 - Remover consulta");
                    System.out.println("4 - Cadastrar paciente");
                    System.out.println("5 - Cadastrar médico");
                    System.out.println("6 - Listar pacientes e médicos");
                    System.out.println("7 - Registrar pagamento de consulta");
                    System.out.println("8 - Atualizar paciente");
                    System.out.println("9 - Remover paciente");
                    System.out.println("10 - Atualizar médico");
                    System.out.println("11 - Remover médico");
                    System.out.println("0 - Sair");
                    System.out.print("Escolha uma opção: ");

                    String opcao = scanner.nextLine().trim();

                    switch (opcao) {
                        case "1" -> agendarConsulta(scanner, pacienteDAO, medicoDAO, consultaDAO);
                        case "2" -> listarConsultas(consultaDAO);
                        case "3" -> removerConsulta(scanner, consultaDAO);
                        case "4" -> cadastrarPaciente(scanner, pacienteDAO);
                        case "5" -> cadastrarMedico(scanner, medicoDAO);
                        case "6" -> listarPessoas(pacienteDAO, medicoDAO);
                        case "7" -> registrarPagamento(scanner, consultaDAO, pagamentoDAO);
                        case "8" -> atualizarPaciente(scanner, pacienteDAO);
                        case "9" -> removerPaciente(scanner, pacienteDAO, consultaDAO);
                        case "10" -> atualizarMedico(scanner, medicoDAO);
                        case "11" -> removerMedico(scanner, medicoDAO, consultaDAO);
                        case "0" -> {
                            rodando = false;
                            System.out.println("Saindo... Até logo!");
                        }
                        default -> System.out.println("Opção inválida. Escolha uma das opções do menu.");
                    }

                } else if (usuarioLogado instanceof Medico medicoLogado) {
                    System.out.println("1 - Agendar consulta");
                    System.out.println("2 - Listar consultas");
                    System.out.println("3 - Remover consulta");
                    System.out.println("4 - Cadastrar paciente");
                    System.out.println("5 - Listar pacientes e médicos");
                    System.out.println("6 - Registrar pagamento de consulta");
                    System.out.println("0 - Sair");
                    System.out.print("Escolha uma opção: ");

                    String opcao = scanner.nextLine().trim();

                    switch (opcao) {
                        case "1" -> agendarConsulta(scanner, pacienteDAO, medicoDAO, consultaDAO);
                        case "2" -> listarConsultas(consultaDAO);
                        case "3" -> removerConsulta(scanner, consultaDAO);
                        case "4" -> cadastrarPaciente(scanner, pacienteDAO);
                        case "5" -> listarPessoas(pacienteDAO, medicoDAO);
                        case "6" -> registrarPagamento(scanner, consultaDAO, pagamentoDAO);
                        case "0" -> {
                            rodando = false;
                            System.out.println("Saindo... Até logo! Dr(a). " + medicoLogado.getNome());
                        }
                        default -> System.out.println("Opção inválida. Escolha uma das opções do menu.");
                    }} else if (usuarioLogado instanceof Paciente pacienteLogado) {
                    System.out.println("1 - Agendar minha consulta");
                    System.out.println("2 - Listar consultas");
                    System.out.println("3 - Ver meu histórico médico");
                    System.out.println("0 - Sair");
                    System.out.print("Escolha uma opção: ");

                    String opcao = scanner.nextLine().trim();

                    switch (opcao) {
                        case "1" -> agendarConsultaParaPaciente(scanner, pacienteLogado, medicoDAO, consultaDAO);
                        case "2" -> listarConsultas(consultaDAO);
                        case "3" -> System.out.println("Histórico médico: " + pacienteLogado.getHistoricoMedico());
                        case "0" -> {
                            rodando = false;
                            System.out.println("Saindo... Até logo!");
                        }
                        default -> System.out.println("Opção inválida. Escolha uma das opções do menu.");
                    }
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
        }try {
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

    private static void agendarConsultaParaPaciente(
        Scanner scanner,
        Paciente pacienteLogado,
        MedicoDAO medicoDAO,
        ConsultaDAO consultaDAO
    ) throws SQLException {
        System.out.println("\n--- Agendar Consulta ---");
        List<Medico> medicos = medicoDAO.listarTodos();

        if (medicos.isEmpty()) {
            System.out.println("Nenhum médico cadastrado no momento.");
            return;
        }

        System.out.println("Médicos disponíveis:");
        for (Medico m : medicos) {
            System.out.printf("  ID %d - %s (%s)%n", m.getId(), m.getNome(), m.getEspecialidade());
        }
        System.out.print("Informe o ID do médico: ");
        int idMedico = Integer.parseInt(scanner.nextLine().trim());

        Medico medico = medicoDAO.buscarPorId(idMedico);
        if (medico == null) {
            System.out.println("Médico não encontrado.");
            return;
        }

        try {
            System.out.print("Data (AAAA-MM-DD, ex.: 2026-12-15): ");
            LocalDate data = LocalDate.parse(scanner.nextLine().trim());

            System.out.print("Horário (HH:MM, ex.: 14:30): ");
            LocalTime horario = LocalTime.parse(scanner.nextLine().trim());

            Consulta consulta = new Consulta(0, pacienteLogado, medico, data, horario);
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

    private static void removerConsulta(Scanner scanner, ConsultaDAO consultaDAO) throws SQLException {
        System.out.println("\n--- Remover Consulta ---");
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

        System.out.print("Informe o ID da consulta para remover: ");
        int idConsulta = Integer.parseInt(scanner.nextLine().trim());

        Consulta existente = consultaDAO.buscarPorId(idConsulta);
        if (existente == null) {
            System.out.println("Consulta não encontrada.");
            return;
        }System.out.printf(
            "Confirma remover a consulta ID %d (%s com %s em %s às %s)? (s/n): ",
            existente.getId(),
            existente.getPaciente().getNome(),
            existente.getMedico().getNome(),
            existente.getData(),
            existente.getHorario()
        );
        String confirmacao = scanner.nextLine().trim();
        if (!"s".equalsIgnoreCase(confirmacao)) {
            System.out.println("Remoção cancelada.");
            return;
        }

        if (consultaDAO.remover(idConsulta)) {
            System.out.println("Consulta removida com sucesso!");
        } else {
            System.out.println("Não foi possível remover a consulta.");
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

        Pagamento pagamentoExistente = pagamentoDAO.buscarPorConsultaId(consulta.getId());
        if (pagamentoExistente != null) {
            System.out.printf(
                "Esta consulta já possui pagamento (ID %d | Valor: R$ %.2f | Status: %s).%n",
                pagamentoExistente.getId(),
                pagamentoExistente.getValor(),
                pagamentoExistente.getStatus()
            );
            System.out.print("Deseja atualizar o valor e processar novamente? (s/n): ");
            if (!"s".equalsIgnoreCase(scanner.nextLine().trim())) {
                return;
            }
            System.out.print("Novo valor da consulta (ex.: 250.00): ");
            double novoValor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            Pagamento atualizado = new Pagamento(pagamentoExistente.getId(), novoValor);
            atualizado.processarPagamento();
            pagamentoDAO.atualizar(atualizado, consulta.getId());
            System.out.printf("Pagamento atualizado!! ID: %d | Valor: R$ %.2f | Status: %s%n",
                atualizado.getId(), atualizado.getValor(), atualizado.getStatus());
            return;
        }System.out.print("Valor da consulta (ex.: 250.00): ");
        double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));

        Pagamento pagamento = new Pagamento(0, valor);
        pagamento.processarPagamento();
        Pagamento salvo = pagamentoDAO.salvar(pagamento, consulta.getId());
        System.out.printf("Pagamento registrado!! ID: %d | Valor: R$ %.2f | Status: %s%n",
            salvo.getId(), salvo.getValor(), salvo.getStatus());
    }

    private static void atualizarPaciente(Scanner scanner, PacienteDAO pacienteDAO) throws SQLException {
        System.out.println("\n--- Atualizar Paciente ---");
        List<Paciente> pacientes = pacienteDAO.listarTodos();
        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado.");
            return;
        }

        for (Paciente p : pacientes) {
            System.out.printf("  ID %d - %s (CPF: %s | Tel: %s)%n",
                p.getId(), p.getNome(), p.getCpf(), p.getTelefone());
        }

        System.out.print("Informe o ID do paciente para atualizar: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Paciente atual = pacienteDAO.buscarPorId(id);
        if (atual == null) {
            System.out.println("Paciente não encontrado.");
            return;
        }

        System.out.printf("Novo nome [%s] (Enter para manter): ", atual.getNome());
        String nome = scanner.nextLine().trim();
        if (nome.isEmpty()) nome = atual.getNome();

        System.out.printf("Novo CPF [%s] (Enter para manter): ", atual.getCpf());
        String cpf = scanner.nextLine().trim();
        if (cpf.isEmpty()) cpf = atual.getCpf();

        System.out.printf("Novo telefone [%s] (Enter para manter): ", atual.getTelefone());
        String telefone = scanner.nextLine().trim();
        if (telefone.isEmpty()) telefone = atual.getTelefone();

        System.out.print("Nova senha (Enter para manter a atual): ");
        String senha = scanner.nextLine();
        if (senha.isEmpty()) senha = atual.getSenha();

        System.out.printf("Novo histórico médico [%s] (Enter para manter): ", atual.getHistoricoMedico());
        String historico = scanner.nextLine().trim();
        if (historico.isEmpty()) historico = atual.getHistoricoMedico();

        Paciente atualizado = new Paciente(atual.getId(), nome, cpf, telefone, senha, historico);
        if (pacienteDAO.atualizar(atualizado)) {
            System.out.println("Paciente atualizado com sucesso!");
        } else {
            System.out.println("Não foi possível atualizar o paciente.");
        }
    }

    private static void removerPaciente(
        Scanner scanner,
        PacienteDAO pacienteDAO,
        ConsultaDAO consultaDAO
    ) throws SQLException {
        System.out.println("\n--- Remover Paciente ---");
        List<Paciente> pacientes = pacienteDAO.listarTodos();
        if (pacientes.isEmpty()) {
            System.out.println("Nenhum paciente cadastrado.");
            return;
        }

        for (Paciente p : pacientes) {
            System.out.printf("  ID %d - %s (CPF: %s)%n", p.getId(), p.getNome(), p.getCpf());
        }

        System.out.print("Informe o ID do paciente para remover: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Paciente existente = pacienteDAO.buscarPorId(id);
        if (existente == null) {
            System.out.println("Paciente não encontrado.");
            return;
        }List<Consulta> consultasVinculadas = consultaDAO.listarPorPaciente(id);
        if (!consultasVinculadas.isEmpty()) {
            System.out.printf(
                "Atenção: o paciente '%s' possui %d consulta(s) vinculada(s).%n",
                existente.getNome(),
                consultasVinculadas.size()
            );
            System.out.print("Deseja remover o paciente E todas as consultas/pagamentos vinculados a ele? (s/n): ");
            if (!"s".equalsIgnoreCase(scanner.nextLine().trim())) {
                System.out.println("Remoção cancelada.");
                return;
            }
            consultaDAO.removerPorPaciente(id);
        } else {
            System.out.printf("Confirma remover o paciente '%s' (ID %d)? (s/n): ", existente.getNome(), existente.getId());
            if (!"s".equalsIgnoreCase(scanner.nextLine().trim())) {
                System.out.println("Remoção cancelada.");
                return;
            }
        }

        if (pacienteDAO.remover(id)) {
            System.out.println("Paciente removido com sucesso!");
        } else {
            System.out.println("Não foi possível remover o paciente.");
        }
    }

    private static void atualizarMedico(Scanner scanner, MedicoDAO medicoDAO) throws SQLException {
        System.out.println("\n--- Atualizar Médico ---");
        List<Medico> medicos = medicoDAO.listarTodos();
        if (medicos.isEmpty()) {
            System.out.println("Nenhum médico cadastrado.");
            return;
        }

        for (Medico m : medicos) {
            System.out.printf("  ID %d - %s (CRM: %s | Esp: %s)%n",
                m.getId(), m.getNome(), m.getCrm(), m.getEspecialidade());
        }

        System.out.print("Informe o ID do médico para atualizar: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Medico atual = medicoDAO.buscarPorId(id);
        if (atual == null) {
            System.out.println("Médico não encontrado.");
            return;
        }

        System.out.printf("Novo nome [%s] (Enter para manter): ", atual.getNome());
        String nome = scanner.nextLine().trim();
        if (nome.isEmpty()) nome = atual.getNome();

        System.out.printf("Novo CPF [%s] (Enter para manter): ", atual.getCpf());
        String cpf = scanner.nextLine().trim();
        if (cpf.isEmpty()) cpf = atual.getCpf();

        System.out.printf("Novo telefone [%s] (Enter para manter): ", atual.getTelefone());
        String telefone = scanner.nextLine().trim();
        if (telefone.isEmpty()) telefone = atual.getTelefone();

        System.out.print("Nova senha (Enter para manter a atual): ");
        String senha = scanner.nextLine();
        if (senha.isEmpty()) senha = atual.getSenha();

        System.out.printf("Novo CRM [%s] (Enter para manter): ", atual.getCrm());
        String crm = scanner.nextLine().trim();
        if (crm.isEmpty()) crm = atual.getCrm();

        System.out.printf("Nova especialidade [%s] (Enter para manter): ", atual.getEspecialidade());
        String especialidade = scanner.nextLine().trim();
        if (especialidade.isEmpty()) especialidade = atual.getEspecialidade();

        Medico atualizado = new Medico(atual.getId(), nome, cpf, telefone, senha, crm, especialidade);
        if (medicoDAO.atualizar(atualizado)) {
            System.out.println("Médico atualizado com sucesso!");
        } else {
            System.out.println("Não foi possível atualizar o médico.");
        }
    }private static void removerMedico(
        Scanner scanner,
        MedicoDAO medicoDAO,
        ConsultaDAO consultaDAO
    ) throws SQLException {
        System.out.println("\n--- Remover Médico ---");
        List<Medico> medicos = medicoDAO.listarTodos();
        if (medicos.isEmpty()) {
            System.out.println("Nenhum médico cadastrado.");
            return;
        }

        for (Medico m : medicos) {
            System.out.printf("  ID %d - %s (CRM: %s)%n", m.getId(), m.getNome(), m.getCrm());
        }

        System.out.print("Informe o ID do médico para remover: ");
        int id = Integer.parseInt(scanner.nextLine().trim());

        Medico existente = medicoDAO.buscarPorId(id);
        if (existente == null) {
            System.out.println("Médico não encontrado.");
            return;
        }

        List<Consulta> consultasVinculadas = consultaDAO.listarPorMedico(id);
        if (!consultasVinculadas.isEmpty()) {
            System.out.printf(
                "Atenção: o médico '%s' possui %d consulta(s) vinculada(s).%n",
                existente.getNome(),
                consultasVinculadas.size()
            );
            System.out.print("Deseja remover o médico E todas as consultas/pagamentos vinculados a ele? (s/n): ");
            if (!"s".equalsIgnoreCase(scanner.nextLine().trim())) {
                System.out.println("Remoção cancelada.");
                return;
            }
            consultaDAO.removerPorMedico(id);
        } else {
            System.out.printf("Confirma remover o médico '%s' (ID %d)? (s/n): ", existente.getNome(), existente.getId());
            if (!"s".equalsIgnoreCase(scanner.nextLine().trim())) {
                System.out.println("Remoção cancelada.");
                return;
            }
        }

        if (medicoDAO.remover(id)) {
            System.out.println("Médico removido com sucesso!");
        } else {
            System.out.println("Não foi possível remover o médico.");
        }
    }
}