package br.edu.ifg.academico;

/** Superclasse: dados comuns a qualquer pessoa do sistema. */
public class Pessoa {

    private String nome;
    private String cpf;
    private String email;

    public Pessoa(String nome, String cpf, String email) {
        setNome(nome);
        this.cpf = cpf;
        this.email = email;
    }

    public String getNome() {
        return nome;
    }

    // Encapsulamento: o setter valida o dado antes de gravar.
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return nome;
    }
}
