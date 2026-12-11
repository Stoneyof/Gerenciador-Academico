package br.edu.ifg.academico;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/** Relatório geral: uma linha por aluno em cada disciplina + resumo e estatísticas. */
public class RelatorioTurma implements Relatorio {

    @Override
    public void gerar(Collection<MatriculaDisciplina> matriculas) {
        System.out.println("\n===== RELATÓRIO GERAL =====");
        if (matriculas.isEmpty()) {
            System.out.println("Nenhuma matrícula cadastrada.");
            return;
        }

        String formato = "%-10s %-20s %-6s %-34s %-26s %7s  %s%n";
        System.out.printf(formato, "Matrícula", "Aluno", "Tipo", "Disciplina", "Notas", "Média", "Situação");

        Set<Aluno> alunosDistintos = new HashSet<>();
        int aprovados = 0;
        double soma = 0;
        MatriculaDisciplina melhor = null;
        MatriculaDisciplina pior = null;

        for (MatriculaDisciplina m : matriculas) {
            Aluno a = m.getAluno();
            double media = m.getMedia();
            System.out.printf(formato, a.getMatricula(), a.getNome(), a instanceof AlunoPos ? "Pós" : "Grad.",
                    m.getDisciplina().getNome(), m.notasFormatadas(), Formatador.nota(media), m.getSituacao());

            alunosDistintos.add(a);
            soma += media;
            if (m.aprovado()) {
                aprovados++;
            }
            if (melhor == null || media > melhor.getMedia()) {
                melhor = m;
            }
            if (pior == null || media < pior.getMedia()) {
                pior = m;
            }
        }

        int total = matriculas.size();
        System.out.println("\n----- RESUMO -----");
        System.out.println("Alunos: " + alunosDistintos.size() + " | Matrículas em disciplinas: " + total);
        System.out.println("Aprovações: " + aprovados + " | Reprovações: " + (total - aprovados));
        System.out.println("Média geral: " + Formatador.nota(soma / total));
        System.out.println("Maior média: " + descrever(melhor));
        System.out.println("Menor média: " + descrever(pior));
    }

    private String descrever(MatriculaDisciplina m) {
        return m.getAluno().getNome() + " em " + m.getDisciplina().getNome() + " (" + Formatador.nota(m.getMedia()) + ")";
    }
}
