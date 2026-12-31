package com.minhaagenda.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Acorda quando um alarme toca ou quando um botão da notificação é tocado. */
public class AlarmeReceiver extends BroadcastReceiver {

    private static final long ADIAR = 10 * 60_000L;

    @Override
    public void onReceive(Context ctx, Intent i) {
        AppDatabase db = AppDatabase.get(ctx);

        long anotacaoId = i.getLongExtra(Agendador.EXTRA_ANOTACAO, -1);
        if (anotacaoId != -1) {
            Anotacao a = db.anotacaoDao().buscar(anotacaoId);
            if (a != null && a.lembrar) Notificacoes.anotacao(ctx, a);
            return;
        }

        long atividadeId = i.getLongExtra(Agendador.EXTRA_ATIVIDADE, -1);
        if (atividadeId != -1) {
            Atividade a = db.atividadeDao().buscar(atividadeId);
            if (a != null && !a.concluida) Notificacoes.atividade(ctx, a);
            return;
        }

        long id = i.getLongExtra(Agendador.EXTRA_REMEDIO, -1);
        String data = i.getStringExtra(Agendador.EXTRA_DATA);
        String hora = i.getStringExtra(Agendador.EXTRA_HORA);
        Remedio r = db.remedioDao().buscar(id);
        if (r == null || data == null || hora == null) return;

        String chave = Agendador.chave(id, hora);
        boolean tomado = db.remedioDao().contarTomada(id, data, hora) > 0;

        if (Agendador.ACAO_TOMEI.equals(i.getAction())) {
            if (!tomado) {
                Tomada t = new Tomada();
                t.remedioId = id;
                t.data = data;
                t.hora = hora;
                t.tomadoEm = System.currentTimeMillis();
                db.remedioDao().inserirTomada(t);
            }
            Agendador.cancelarRepeticao(ctx, id, hora);
            Notificacoes.fechar(ctx, chave);

        } else if (Agendador.ACAO_ADIAR.equals(i.getAction())) {
            Notificacoes.fechar(ctx, chave);
            if (!tomado) {
                Agendador.agendarRepeticao(ctx, id, data, hora, System.currentTimeMillis() + ADIAR);
            }

        } else if (Agendador.ACAO_AVISAR.equals(i.getAction())) {
            boolean repeticao = i.getBooleanExtra(Agendador.EXTRA_REPETICAO, false);
            // O alarme normal já deixa marcado o da próxima vez.
            if (!repeticao) Agendador.agendarProxima(ctx, r, hora);
            if (tomado) return;

            Notificacoes.remedio(ctx, r, data, hora, repeticao);

            long proximo = System.currentTimeMillis() + Math.max(r.intervaloMin, 1) * 60_000L;
            if (r.insistir && proximo - Horarios.momento(data, hora) < Horarios.LIMITE_REPETICAO) {
                Agendador.agendarRepeticao(ctx, id, data, hora, proximo);
            }
        }
    }
}
