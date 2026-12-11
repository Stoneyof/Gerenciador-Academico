package br.edu.ifg.academico;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GerenciadorAcademico {

    // ArrayList: lista que cresce a cada cadastro.
    private final ArrayList<Aluno> alunos = new ArrayList<>();
    // Map: busca direta pela matrícula (chave única).
    private final Map<String, Aluno> turma = new HashMap<>();
    private final ArrayList<Disciplina> disciplinas = new ArrayList<>();

    // ---- Alunos ----
    public boolean cadastrar(Aluno aluno) {
        if (turma.containsKey(aluno.getMatricula())) {
            return false;
        }
        alunos.add(aluno);
        turma.put(aluno.getMatricula(), aluno);
        return true;
    }

    // Overload: todo aluno cadastrado pelo sistema já entra matriculado em uma disciplina.
    public boolean cadastrar(Aluno aluno, Disciplina disciplina) {
        if (!cadastrar(aluno)) {
            return false;
        }
        disciplina.matricular(aluno);
        return true;
    }

    public Aluno buscar(String matricula) {
        return turma.get(matricula);
    }

    // Busca por parte do nome, sem diferenciar maiúsculas de minúsculas.
    public List<Aluno> buscarPorNome(String trecho) {
        List<Aluno> resultado = new ArrayList<>();
        if (trecho == null || trecho.isBlank()) {
            return resultado;
        }
        String busca = trecho.trim().toLowerCase();
        for (Aluno a : alunos) {
            if (a.getNome().toLowerCase().contains(busca)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    public boolean atualizar(String matricula, String novoNome, String novoEmail) {
        Aluno aluno = buscar(matricula);
        if (aluno == null) {
            return false;
        }
        aluno.setNome(novoNome);
        aluno.setEmail(novoEmail);
        return true;
    }

    public boolean remover(String matricula) {
        Aluno aluno = turma.remove(matricula);
        if (aluno == null) {
            return false;
        }
        alunos.remove(aluno);
        for (Disciplina d : disciplinas) {
            d.remover(aluno);
        }
        return true;
    }

    public List<Aluno> getAlunos() {
        return new ArrayList<>(alunos);
    }

    // ---- Disciplinas e matrículas ----
    public Disciplina criarDisciplina(String nome, Professor professor, int qtdNotas) {
        Disciplina d = new Disciplina(nome, professor, qtdNotas);
        disciplinas.add(d);
        return d;
    }

    public List<Disciplina> getDisciplinas() {
        return new ArrayList<>(disciplinas);
    }

    public boolean matricular(String matricula, int indiceDisciplina) {
        Aluno aluno = buscar(matricula);
        if (aluno == null || indiceDisciplina < 0 || indiceDisciplina >= disciplinas.size()) {
            return false;
        }
        return disciplinas.get(indiceDisciplina).matricular(aluno);
    }

    public List<MatriculaDisciplina> matriculasDoAluno(Aluno aluno) {
        List<MatriculaDisciplina> resultado = new ArrayList<>();
        for (Disciplina d : disciplinas) {
            MatriculaDisciplina m = d.getMatricula(aluno);
            if (m != null) {
                resultado.add(m);
            }
        }
        return resultado;
    }

    public List<MatriculaDisciplina> todasAsMatriculas() {
        List<MatriculaDisciplina> resultado = new ArrayList<>();
        for (Disciplina d : disciplinas) {
            resultado.addAll(d.getMatriculas());
        }
        return resultado;
    }

    // ---- Relatórios ----
    public void gerar(Relatorio relatorio) {
        relatorio.gerar(todasAsMatriculas());
    }

    // Overload: gera o relatório só com as matrículas de um aluno.
    public void gerar(Relatorio relatorio, Aluno aluno) {
        relatorio.gerar(matriculasDoAluno(aluno));
    }
}
