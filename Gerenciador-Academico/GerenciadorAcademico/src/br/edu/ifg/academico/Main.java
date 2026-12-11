package br.edu.ifg.academico;

import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final GerenciadorAcademico sistema = new GerenciadorAcademico();
    private static final Repositorio repositorio = new Repositorio("dados_academicos.txt");

    /** Lançada quando o usuário digita "v" ou "voltar" em qualquer pergunta. */
    private static class VoltarException extends RuntimeException {
    }

    public static void main(String[] args) {
        repositorio.carregar(sistema);
        System.out.println("Arquivo de dados: " + repositorio.getArquivo());
        System.out.println("Alunos carregados: " + sistema.getAlunos().size());
        int opcao;
        do {
            mostrarMenu();
            opcao = lerOpcaoMenu();
            try {
                executar(opcao);
                repositorio.salvar(sistema);
            } catch (VoltarException e) {
                System.out.println("Operação cancelada.");
            } catch (IllegalArgumentException e) {
                System.out.println("Erro: " + e.getMessage());
            }
            // Resultado, erro ou cancelamento: sempre espera o usuário ler antes de voltar ao menu.
            if (opcao != 0) {
                pausar();
            }
        } while (opcao != 0);
        System.out.println("Encerrando o sistema. Até logo!");
    }

    // ---------- Menu ----------

    private static void mostrarMenu() {
        System.out.println("\n===== GERENCIADOR ACADÊMICO =====");
        System.out.println("1 - Cadastrar aluno");
        System.out.println("2 - Lançar nota");
        System.out.println("3 - Boletim do aluno (por matrícula ou nome)");
        System.out.println("4 - Atualizar aluno");
        System.out.println("5 - Remover aluno");
        System.out.println("6 - Relatório geral da turma");
        System.out.println("7 - Criar disciplina");
        System.out.println("8 - Matricular aluno em outra disciplina");
        System.out.println("9 - Listar disciplinas");
        System.out.println("0 - Sair");
    }

    private static void executar(int opcao) {
        switch (opcao) {
            case 1 -> cadastrarAluno();
            case 2 -> lancarNota();
            case 3 -> boletimDoAluno();
            case 4 -> atualizarAluno();
            case 5 -> removerAluno();
            case 6 -> sistema.gerar(new RelatorioTurma());
            case 7 -> criarDisciplina();
            case 8 -> matricular();
            case 9 -> listarDisciplinas();
            case 0 -> { }
            default -> System.out.println("Opção inválida.");
        }
    }

    // Mantém o resultado na tela até o usuário apertar Enter.
    private static void pausar() {
        System.out.print("\nPressione Enter para voltar ao menu...");
        scanner.nextLine();
    }

    private static void titulo(String texto) {
        System.out.println("\n--- " + texto + " (digite v para voltar) ---");
    }

    // ---------- Alunos ----------

    private static void cadastrarAluno() {
        titulo("Cadastrar aluno");
        Disciplina disciplina = escolherDisciplina();
        if (disciplina == null) {
            return;
        }
        boolean pos = lerTexto("É aluno de pós-graduação? (s/n): ").equalsIgnoreCase("s");
        String nome = lerTexto("Nome: ");
        String matricula = lerTexto("Matrícula: ");

        Aluno aluno = pos ? new AlunoPos(nome, "", "", matricula) : new Aluno(nome, matricula);
        if (sistema.cadastrar(aluno, disciplina)) {
            System.out.println("Aluno cadastrado e matriculado em " + disciplina.getNome() + "!");
        } else {
            System.out.println("Já existe aluno com essa matrícula.");
        }
    }

    private static void lancarNota() {
        titulo("Lançar nota");
        Aluno aluno = escolherAluno();
        if (aluno == null) {
            return;
        }
        MatriculaDisciplina matricula = escolherMatricula(aluno);
        if (matricula == null) {
            return;
        }
        System.out.println("Notas atuais: " + matricula.notasFormatadas());
        int indice = lerInt("Qual nota (1 a " + matricula.getQtdNotas() + ")? ") - 1;
        double nota = lerDouble("Nota (0 a 10): ");
        matricula.setNota(indice, nota);
        System.out.println("Nota lançada para " + aluno.getNome() + " em " + matricula.getDisciplina().getNome() + "!");
    }

    private static void boletimDoAluno() {
        titulo("Boletim do aluno");
        Aluno aluno = escolherAluno();
        if (aluno != null) {
            sistema.gerar(new RelatorioBoletim(aluno), aluno);
        }
    }

    private static void atualizarAluno() {
        titulo("Atualizar aluno");
        Aluno aluno = escolherAluno();
        if (aluno == null) {
            return;
        }
        String nome = lerTexto("Novo nome (atual: " + aluno.getNome() + "): ");
        String email = lerTexto("Novo e-mail: ");
        sistema.atualizar(aluno.getMatricula(), nome, email);
        System.out.println("Aluno atualizado!");
    }

    private static void removerAluno() {
        titulo("Remover aluno");
        Aluno aluno = escolherAluno();
        if (aluno == null) {
            return;
        }
        if (lerTexto("Remover " + aluno + "? (s/n): ").equalsIgnoreCase("s")) {
            sistema.remover(aluno.getMatricula());
            System.out.println("Aluno removido!");
        } else {
            System.out.println("Operação cancelada.");
        }
    }

    // ---------- Disciplinas ----------

    private static void criarDisciplina() {
        titulo("Criar disciplina");
        String nomeDisciplina = lerTexto("Nome da disciplina: ");
        String nomeProfessor = lerTexto("Nome do professor: ");
        String siape = lerTexto("SIAPE do professor: ");
        int qtdNotas = lerInt("Quantas notas tem a disciplina (1 a " + Disciplina.MAX_NOTAS + ")? ");
        sistema.criarDisciplina(nomeDisciplina, new Professor(nomeProfessor, "", "", siape), qtdNotas);
        System.out.println("Disciplina criada!");
    }

    private static void listarDisciplinas() {
        System.out.println("\n--- Disciplinas ---");
        List<Disciplina> lista = sistema.getDisciplinas();
        if (lista.isEmpty()) {
            System.out.println("Nenhuma disciplina cadastrada.");
        }
        for (int i = 0; i < lista.size(); i++) {
            Disciplina d = lista.get(i);
            System.out.println((i + 1) + " - " + d + " | Matriculados: " + d.totalMatriculados());
            d.listarAlunos();
        }
    }

    private static void matricular() {
        titulo("Matricular aluno em outra disciplina");
        Disciplina disciplina = escolherDisciplina();
        if (disciplina == null) {
            return;
        }
        Aluno aluno = escolherAluno();
        if (aluno == null) {
            return;
        }
        System.out.println(disciplina.matricular(aluno)
                ? aluno.getNome() + " matriculado em " + disciplina.getNome() + "!"
                : "O aluno já está matriculado nessa disciplina.");
    }

    // ---------- Escolhas auxiliares ----------

    // Mostra as disciplinas e devolve a escolhida (ou null).
    private static Disciplina escolherDisciplina() {
        List<Disciplina> lista = sistema.getDisciplinas();
        if (lista.isEmpty()) {
            System.out.println("Cadastre uma disciplina primeiro (opção 7).");
            return null;
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.println((i + 1) + " - " + lista.get(i));
        }
        int numero = lerInt("Número da disciplina: ") - 1;
        if (numero < 0 || numero >= lista.size()) {
            System.out.println("Disciplina inválida.");
            return null;
        }
        return lista.get(numero);
    }

    // Escolhe em qual disciplina do aluno a operação será feita.
    private static MatriculaDisciplina escolherMatricula(Aluno aluno) {
        List<MatriculaDisciplina> lista = sistema.matriculasDoAluno(aluno);
        if (lista.isEmpty()) {
            System.out.println("O aluno não está matriculado em nenhuma disciplina.");
            return null;
        }
        if (lista.size() == 1) {
            System.out.println("Disciplina: " + lista.get(0).getDisciplina().getNome());
            return lista.get(0);
        }
        for (int i = 0; i < lista.size(); i++) {
            System.out.println((i + 1) + " - " + lista.get(i).getDisciplina().getNome());
        }
        int numero = lerInt("Número da disciplina: ") - 1;
        if (numero < 0 || numero >= lista.size()) {
            System.out.println("Disciplina inválida.");
            return null;
        }
        return lista.get(numero);
    }

    // Localiza o aluno pela matrícula ou por parte do nome.
    private static Aluno escolherAluno() {
        String busca = lerTexto("Matrícula ou nome do aluno: ");
        Aluno porMatricula = sistema.buscar(busca);
        if (porMatricula != null) {
            return porMatricula;
        }
        List<Aluno> encontrados = sistema.buscarPorNome(busca);
        if (encontrados.isEmpty()) {
            System.out.println("Aluno não encontrado.");
            return null;
        }
        if (encontrados.size() == 1) {
            return encontrados.get(0);
        }
        System.out.println("Vários alunos encontrados:");
        for (Aluno a : encontrados) {
            System.out.println("  " + a);
        }
        System.out.println("Repita a operação informando a matrícula exata.");
        return null;
    }

    // ---------- Leitura de dados ----------

    private static int lerOpcaoMenu() {
        while (true) {
            System.out.print("Escolha uma opção: ");
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número.");
            }
        }
    }

    // Em qualquer pergunta, "v" ou "voltar" cancela a operação e volta ao menu.
    private static String lerTexto(String mensagem) {
        System.out.print(mensagem);
        String texto = scanner.nextLine().trim();
        if (texto.equalsIgnoreCase("v") || texto.equalsIgnoreCase("voltar")) {
            throw new VoltarException();
        }
        return texto;
    }

    private static int lerInt(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(lerTexto(mensagem));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    private static double lerDouble(String mensagem) {
        while (true) {
            try {
                return Double.parseDouble(lerTexto(mensagem).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}
