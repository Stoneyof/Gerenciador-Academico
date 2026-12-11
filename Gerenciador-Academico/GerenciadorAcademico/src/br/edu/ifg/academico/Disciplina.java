package br.edu.ifg.academico;

import java.util.ArrayList;
import java.util.List;

public class Disciplina {

    public static final int MAX_NOTAS = 10;

    private final String nome;
    private final Professor professor;
    private final int qtdNotas;
    private final ArrayList<MatriculaDisciplina> matriculas = new ArrayList<>();

    public Disciplina(String nome, Professor professor, int qtdNotas) {
        if (qtdNotas < 1 || qtdNotas > MAX_NOTAS) {
            throw new IllegalArgumentException("A quantidade de notas deve ficar entre 1 e " + MAX_NOTAS + ".");
        }
        this.nome = nome;
        this.professor = professor;
        this.qtdNotas = qtdNotas;
    }

    public String getNome() {
        return nome;
    }

    public Professor getProfessor() {
        return professor;
    }

    public int getQtdNotas() {
        return qtdNotas;
    }

    public boolean matricular(Aluno aluno) {
        if (getMatricula(aluno) != null) {
            return false;
        }
        matriculas.add(new MatriculaDisciplina(aluno, this));
        return true;
    }

    // Devolve o vínculo do aluno com esta disciplina, ou null se ele não estiver matriculado.
    public MatriculaDisciplina getMatricula(Aluno aluno) {
        for (MatriculaDisciplina m : matriculas) {
            if (m.getAluno().equals(aluno)) {
                return m;
            }
        }
        return null;
    }

    public void remover(Aluno aluno) {
        matriculas.removeIf(m -> m.getAluno().equals(aluno));
    }

    public List<MatriculaDisciplina> getMatriculas() {
        return new ArrayList<>(matriculas);
    }

    public int totalMatriculados() {
        return matriculas.size();
    }

    public void listarAlunos() {
        if (matriculas.isEmpty()) {
            System.out.println("   (nenhum aluno matriculado)");
        }
        for (MatriculaDisciplina m : matriculas) {
            System.out.println("   - " + m.getAluno() + " | Notas: " + m.notasFormatadas()
                    + " | Média: " + Formatador.nota(m.getMedia()) + " | " + m.getSituacao());
        }
    }

    @Override
    public String toString() {
        return nome + " (" + professor + ", " + qtdNotas + " notas)";
    }
}
