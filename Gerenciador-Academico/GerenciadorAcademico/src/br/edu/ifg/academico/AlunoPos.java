package br.edu.ifg.academico;

public class AlunoPos extends Aluno {

    public AlunoPos(String nome, String cpf, String email, String matricula) {
        super(nome, cpf, email, matricula);
    }

    // Override: na pós-graduação a última nota (trabalho final) vale o dobro.
    @Override
    public double calcularMedia(double[] notas) {
        return (somar(notas) + notas[notas.length - 1]) / (notas.length + 1);
    }

    @Override
    public String toString() {
        return super.toString() + " (Pós)";
    }
}
