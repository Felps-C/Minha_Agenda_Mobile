package com.minhaagenda.app;

import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Partes da aparência usadas na lista e no detalhe. */
final class Academico {

    private Academico() {
    }

    static void selo(TextView tv, Atividade a) {
        if (a.concluida) {
            tv.setText("Concluída");
            cor(tv, false);
            return;
        }
        boolean atrasada = Horarios.momento(a.data, a.hora) < System.currentTimeMillis();
        int dias = Prazo.diasAte(Datas.iso(Calendar.getInstance()), a.data);
        tv.setText(Prazo.selo(dias, atrasada));
        cor(tv, atrasada || dias <= 1);
    }

    /** Laranja quando é urgente, roxo nos outros casos. */
    private static void cor(TextView tv, boolean urgente) {
        tv.setBackgroundResource(urgente ? R.drawable.bg_selo_laranja : R.drawable.bg_selo);
        tv.setTextColor(tv.getContext().getColor(
                urgente ? R.color.selo_laranja_texto : R.color.roxo_escuro));
    }

    /** Ex.: "Entrega: Sáb, 12 dez · 23:59" (lista) */
    static String entregaCurta(Atividade a) {
        return "Entrega: " + Datas.curta(a.data) + " · " + a.hora;
    }

    /** Ex.: "Entrega quinta, 10 de dezembro · 23:59" */
    static String entrega(Atividade a) {
        return "Entrega: " + Datas.tituloDia(Datas.deIso(a.data))
                .toLowerCase(new Locale("pt", "BR")) + " · " + a.hora;
    }

    static void progresso(ProgressBar barra, TextView contagem, List<Parte> partes) {
        int feitas = 0;
        for (Parte p : partes) {
            if (p.feita) feitas++;
        }
        barra.setMax(Math.max(partes.size(), 1));
        barra.setProgress(feitas);
        contagem.setText(partes.isEmpty() ? "Sem partes" : feitas + " de " + partes.size() + " partes");
    }
}
