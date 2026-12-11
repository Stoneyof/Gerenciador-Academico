package br.edu.ifg.academico;

public class Professor extends Pessoa {

    private final String siape;

    public Professor(String nome, String cpf, String email, String siape) {
        super(nome, cpf, email);
        this.siape = siape;
    }

    public String getSiape() {
        return siape;
    }

    @Override
    public String toString() {
        return "Prof. " + getNome();
    }
}
