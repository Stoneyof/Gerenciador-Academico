package br.edu.ifg.academico;

public class Aluno extends Pessoa {

    // final: constante que não muda depois de definida.
    public static final double MEDIA_MINIMA = 6.0;

    private final String matricula;

    public Aluno(String nome, String cpf, String email, String matricula) {
        super(nome, cpf, email);
        if (matricula == null || matricula.isBlank()) {
            throw new IllegalArgumentException("A matrícula não pode ser vazia.");
        }
        this.matricula = matricula.trim();
    }

    // Overload (sobrecarga): mesmo construtor com menos parâmetros.
    public Aluno(String nome, String matricula) {
        this(nome, "", "", matricula);
    }

    public String getMatricula() {
        return matricula;
    }

    // Média simples. AlunoPos reescreve este método (override).
    public double calcularMedia(double[] notas) {
        return somar(notas) / notas.length;
    }

    // protected: visível para as subclasses (AlunoPos usa na sua média).
    protected double somar(double[] notas) {
        double soma = 0;
        for (double nota : notas) {
            soma += nota;
        }
        return soma;
    }

    @Override
    public String toString() {
        return getMatricula() + " - " + getNome();
    }
}
