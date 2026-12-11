package br.edu.ifg.academico;

import java.util.Collection;

/** Boletim de um aluno: todas as disciplinas dele, com notas, média e situação. */
public class RelatorioBoletim implements Relatorio {

    private final Aluno aluno;

    public RelatorioBoletim(Aluno aluno) {
        this.aluno = aluno;
    }

    @Override
    public void gerar(Collection<MatriculaDisciplina> matriculas) {
        System.out.println("\n===== BOLETIM =====");
        System.out.println("Aluno: " + aluno.getNome());
        System.out.println("Matrícula: " + aluno.getMatricula());
        System.out.println("Tipo: " + (aluno instanceof AlunoPos ? "Pós-graduação (última nota vale o dobro)" : "Graduação"));

        if (matriculas.isEmpty()) {
            System.out.println("\nO aluno não está matriculado em nenhuma disciplina.");
            return;
        }
        for (MatriculaDisciplina m : matriculas) {
            System.out.println("\n" + m.getDisciplina().getNome() + " (" + m.getDisciplina().getProfessor() + ")");
            for (int i = 0; i < m.getQtdNotas(); i++) {
                System.out.println("  Nota " + (i + 1) + ": " + Formatador.nota(m.getNota(i)));
            }
            System.out.println("  Média: " + Formatador.nota(m.getMedia())
                    + " (mínima: " + Aluno.MEDIA_MINIMA + ") | " + m.getSituacao());
        }
    }
}
