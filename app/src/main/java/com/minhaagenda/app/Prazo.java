package com.minhaagenda.app;

/** Textos de prazo ("Hoje", "Amanhã", "Em 3 dias"). Java puro. */
public final class Prazo {

    private Prazo() {
    }

    public static int diasAte(String hoje, String data) {
        long diferenca = Datas.deIso(data).getTimeInMillis() - Datas.deIso(hoje).getTimeInMillis();
        return (int) Math.round(diferenca / 86_400_000.0);
    }

    /** "atrasada" é verdadeiro quando a data e hora da entrega já passaram. */
    public static String selo(int dias, boolean atrasada) {
        if (atrasada) return "Atrasada";
        if (dias == 0) return "Hoje";
        if (dias == 1) return "Amanhã";
        return "Em " + dias + " dias";
    }
}
