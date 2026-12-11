package br.edu.ifg.academico;

/** Vínculo de um aluno com uma disciplina: guarda as notas daquele aluno naquela disciplina. */
public class MatriculaDisciplina {

    private final Aluno aluno;
    private final Disciplina disciplina;
    private final double[] notas;

    public MatriculaDisciplina(Aluno aluno, Disciplina disciplina) {
        this.aluno = aluno;
        this.disciplina = disciplina;
        this.notas = new double[disciplina.getQtdNotas()];
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public int getQtdNotas() {
        return notas.length;
    }

    public double getNota(int indice) {
        validarIndice(indice);
        return notas[indice];
    }

    public void setNota(int indice, double nota) {
        validarIndice(indice);
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 0 e 10.");
        }
        notas[indice] = nota;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= notas.length) {
            throw new IllegalArgumentException("Esta disciplina tem apenas " + notas.length + " nota(s).");
        }
    }

    // Polimorfismo: Aluno e AlunoPos calculam a média de formas diferentes.
    public double getMedia() {
        return aluno.calcularMedia(notas);
    }

    public boolean aprovado() {
        return getMedia() >= Aluno.MEDIA_MINIMA;
    }

    public String getSituacao() {
        return aprovado() ? "Aprovado" : "Reprovado";
    }

    public String notasFormatadas() {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < notas.length; i++) {
            if (i > 0) {
                texto.append(" | ");
            }
            texto.append(Formatador.nota(notas[i]));
        }
        return texto.toString();
    }
}
