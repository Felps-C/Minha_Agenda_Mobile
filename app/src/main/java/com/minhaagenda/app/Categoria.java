package com.minhaagenda.app;

/** Categorias de Entretenimento. O nome do enum é o que fica salvo. */
public enum Categoria {
    FILME("Filme", "Filmes", R.drawable.ic_filme),
    SERIE("Série", "Séries", R.drawable.ic_serie),
    JOGO("Jogo", "Jogos", R.drawable.ic_jogo),
    LIVRO("Livro", "Livros", R.drawable.ic_livro);

    public final String rotulo;
    public final String plural;
    public final int icone;

    Categoria(String rotulo, String plural, int icone) {
        this.rotulo = rotulo;
        this.plural = plural;
        this.icone = icone;
    }

    /** Devolve null para itens sem categoria. */
    public static Categoria de(String nome) {
        for (Categoria c : values()) {
            if (c.name().equals(nome)) return c;
        }
        return null;
    }

    public static String rotuloDe(String nome) {
        Categoria c = de(nome);
        return c != null ? c.rotulo : "Entretenimento";
    }

    public static int iconeDe(String nome) {
        Categoria c = de(nome);
        return c != null ? c.icone : R.drawable.ic_filme;
    }

    static String quando(Anotacao a) {
        if (a.data.isEmpty()) return "Sem data";
        String dia = a.data.equals(Datas.iso(java.util.Calendar.getInstance()))
                ? "Hoje" : Datas.curta(a.data);
        return dia + " · " + a.hora;
    }
}
