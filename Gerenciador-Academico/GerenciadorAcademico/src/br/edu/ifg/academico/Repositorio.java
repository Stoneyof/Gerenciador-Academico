package br.edu.ifg.academico;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Guarda e recupera os dados em um arquivo de texto (um registro por linha, separado por ";"):
 * DISCIPLINA;nome;professor;siape;qtdNotas
 * ALUNO;tipo;matricula;nome;cpf;email
 * MATRICULA;indiceDisciplina;matriculaDoAluno;nota1;nota2;...
 */
public class Repositorio {

    private static final int QTD_NOTAS_PADRAO = 2;

    private final Path arquivo;

    public Repositorio(String caminho) {
        this.arquivo = Paths.get(caminho);
    }

    public Path getArquivo() {
        return arquivo.toAbsolutePath();
    }

    public void salvar(GerenciadorAcademico sistema) {
        List<String> linhas = new ArrayList<>();
        List<Disciplina> disciplinas = sistema.getDisciplinas();

        for (Disciplina d : disciplinas) {
            linhas.add(String.join(";", "DISCIPLINA", limpar(d.getNome()), limpar(d.getProfessor().getNome()),
                    limpar(d.getProfessor().getSiape()), String.valueOf(d.getQtdNotas())));
        }
        for (Aluno a : sistema.getAlunos()) {
            linhas.add(String.join(";", "ALUNO", a instanceof AlunoPos ? "P" : "G", limpar(a.getMatricula()),
                    limpar(a.getNome()), limpar(a.getCpf()), limpar(a.getEmail())));
        }
        for (int i = 0; i < disciplinas.size(); i++) {
            for (MatriculaDisciplina m : disciplinas.get(i).getMatriculas()) {
                StringBuilder linha = new StringBuilder("MATRICULA;" + i + ";" + limpar(m.getAluno().getMatricula()));
                for (int n = 0; n < m.getQtdNotas(); n++) {
                    linha.append(';').append(m.getNota(n));
                }
                linhas.add(linha.toString());
            }
        }

        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Não foi possível salvar os dados: " + e.getMessage());
        }
    }

    public void carregar(GerenciadorAcademico sistema) {
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            List<String[]> registros = new ArrayList<>();
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                if (!linha.isBlank()) {
                    registros.add(linha.split(";", -1));
                }
            }
            Map<String, double[]> notasAntigas = new HashMap<>();

            // Três passadas, na ordem certa: disciplinas, alunos e matrículas.
            for (String[] c : registros) {
                if (c[0].equals("DISCIPLINA")) {
                    carregarDisciplina(sistema, c);
                }
            }
            for (String[] c : registros) {
                if (c[0].equals("ALUNO")) {
                    carregarAluno(sistema, c, notasAntigas);
                }
            }
            for (String[] c : registros) {
                if (c[0].equals("MATRICULA")) {
                    carregarMatricula(sistema, c, notasAntigas);
                }
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Não foi possível ler o arquivo de dados: " + e.getMessage());
        }
    }

    private void carregarDisciplina(GerenciadorAcademico sistema, String[] c) {
        boolean temQtd = c.length > 4 && !c[4].isBlank();
        int qtdNotas = temQtd ? Integer.parseInt(c[4]) : QTD_NOTAS_PADRAO;
        sistema.criarDisciplina(c[1], new Professor(c[2], "", "", c[3]), qtdNotas);
    }

    private void carregarAluno(GerenciadorAcademico sistema, String[] c, Map<String, double[]> notasAntigas) {
        Aluno aluno = c[1].equals("P") ? new AlunoPos(c[3], c[4], c[5], c[2]) : new Aluno(c[3], c[4], c[5], c[2]);
        sistema.cadastrar(aluno);

        // Compatibilidade: arquivos antigos guardavam duas notas no próprio aluno.
        if (c.length > 7 && !c[6].isBlank()) {
            notasAntigas.put(c[2], new double[]{Double.parseDouble(c[6]), Double.parseDouble(c[7])});
        }
    }

    private void carregarMatricula(GerenciadorAcademico sistema, String[] c, Map<String, double[]> notasAntigas) {
        sistema.matricular(c[2], Integer.parseInt(c[1]));
        Aluno aluno = sistema.buscar(c[2]);
        Disciplina disciplina = sistema.getDisciplinas().get(Integer.parseInt(c[1]));
        MatriculaDisciplina matricula = disciplina.getMatricula(aluno);

        double[] notas = new double[0];
        if (c.length > 3) {
            notas = new double[c.length - 3];
            for (int i = 0; i < notas.length; i++) {
                notas[i] = Double.parseDouble(c[3 + i]);
            }
        } else if (notasAntigas.containsKey(c[2])) {
            notas = notasAntigas.get(c[2]);
        }
        for (int i = 0; i < notas.length && i < matricula.getQtdNotas(); i++) {
            matricula.setNota(i, notas[i]);
        }
    }

    // Remove caracteres que quebrariam o formato do arquivo.
    private String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\n", " ").replace("\r", " ");
    }
}
