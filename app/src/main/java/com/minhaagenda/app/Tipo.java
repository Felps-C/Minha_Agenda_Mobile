package com.minhaagenda.app;

/**
 * Tipos de anotação, cada um com a sua cor (as mesmas do protótipo).
 * O nome do enum (ex.: "TRABALHO") é o que fica salvo no banco.
 */
public enum Tipo {
    TRABALHO("Trabalho", R.color.tipo_trabalho),
    EVENTO("Evento", R.color.tipo_evento),
    AUTOCUIDADO("Autocuidado", R.color.tipo_autocuidado),
    ACADEMICO("Acadêmico", R.color.tipo_academico),
    ENTRETENIMENTO("Entretenimento", R.color.tipo_entretenimento);

    public final String rotulo;
    public final int cor;

    Tipo(String rotulo, int cor) {
        this.rotulo = rotulo;
        this.cor = cor;
    }

    public static Tipo de(String nome) {
        try {
            return Tipo.valueOf(nome);
        } catch (Exception e) {
            return TRABALHO;
        }
    }
}
