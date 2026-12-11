package br.edu.ifg.academico;

import java.util.Collection;

/** Contrato: todo relatório sabe gerar a si mesmo a partir de uma coleção de matrículas em disciplinas. */
public interface Relatorio {

    void gerar(Collection<MatriculaDisciplina> matriculas);
}
