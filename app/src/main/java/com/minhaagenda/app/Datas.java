package com.minhaagenda.app;

import java.util.Calendar;
import java.util.Locale;

/** Funções de data. Datas são salvas como texto "aaaa-mm-dd" e horas como "hh:mm". */
public final class Datas {

    private static final String[] MESES = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"};

    private static final String[] DIAS = {
            "Domingo", "Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado"};

    private Datas() {
    }

    public static String iso(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    public static Calendar deIso(String s) {
        String[] p = s.split("-");
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(Integer.parseInt(p[0]), Integer.parseInt(p[1]) - 1, Integer.parseInt(p[2]), 12, 0, 0);
        return c;
    }

    /** Ex.: "Dezembro 2026" */
    public static String tituloMes(Calendar c) {
        return MESES[c.get(Calendar.MONTH)] + " " + c.get(Calendar.YEAR);
    }

    /** Ex.: "Segunda, 14 de dezembro" */
    public static String tituloDia(Calendar c) {
        return DIAS[c.get(Calendar.DAY_OF_WEEK) - 1] + ", " + c.get(Calendar.DAY_OF_MONTH)
                + " de " + MESES[c.get(Calendar.MONTH)].toLowerCase(new Locale("pt", "BR"));
    }

    /** Ex.: "14/12/2026" */
    public static String formatar(Calendar c) {
        return String.format(Locale.US, "%02d/%02d/%04d",
                c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR));
    }

    public static String hora(int h, int m) {
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    /** Ex.: "Sáb, 12 dez" */
    public static String curta(String iso) {
        String[] semana = {"Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"};
        String[] meses = {"jan", "fev", "mar", "abr", "mai", "jun",
                "jul", "ago", "set", "out", "nov", "dez"};
        Calendar c = deIso(iso);
        return semana[c.get(Calendar.DAY_OF_WEEK) - 1] + ", "
                + c.get(Calendar.DAY_OF_MONTH) + " " + meses[c.get(Calendar.MONTH)];
    }
}
