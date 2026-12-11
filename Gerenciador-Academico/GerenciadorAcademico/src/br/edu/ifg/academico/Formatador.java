package br.edu.ifg.academico;

/** Classe com acesso default (sem public): só é visível dentro do pacote. */
class Formatador {

    static String nota(double valor) {
        return String.format("%.2f", valor);
    }
}
