package com.minhaagenda.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** Marca e cancela os alarmes no Android. */
public final class Agendador {

    public static final String ACAO_AVISAR = "com.minhaagenda.app.AVISAR";
    public static final String ACAO_TOMEI = "com.minhaagenda.app.TOMEI";
    public static final String ACAO_ADIAR = "com.minhaagenda.app.ADIAR";

    public static final String EXTRA_REMEDIO = "remedioId";
    public static final String EXTRA_ANOTACAO = "anotacaoId";
    public static final String EXTRA_ATIVIDADE = "atividadeId";
    public static final String EXTRA_DATA = "data";
    public static final String EXTRA_HORA = "hora";
    public static final String EXTRA_REPETICAO = "repeticao";

    private Agendador() {
    }

    // ---------- Remédios ----------

    /** Identifica um horário de um remédio (usado nos alarmes e na notificação). */
    public static String chave(long remedioId, String hora) {
        return "agenda://remedio/" + remedioId + "/" + hora;
    }

    public static Set<String> horasDe(Remedio r) {
        Set<String> horas = new HashSet<>();
        for (String h : r.horarios.split(",")) {
            if (!h.trim().isEmpty()) horas.add(h.trim());
        }
        return horas;
    }

    public static Intent intentRemedio(Context ctx, String acao, long id, String data,
                                       String hora, boolean repeticao) {
        // O "data" do Intent diferencia um alarme do outro.
        String uri = chave(id, hora) + (repeticao ? "/repetir" : "") + "/" + acao;
        return new Intent(ctx, AlarmeReceiver.class)
                .setAction(acao)
                .setData(Uri.parse(uri))
                .putExtra(EXTRA_REMEDIO, id)
                .putExtra(EXTRA_DATA, data)
                .putExtra(EXTRA_HORA, hora)
                .putExtra(EXTRA_REPETICAO, repeticao);
    }

    /** Marca o próximo aviso normal desse horário. */
    public static void agendarProxima(Context ctx, Remedio r, String hora) {
        long quando = Horarios.proxima(hora, r.dias, System.currentTimeMillis());
        if (quando < 0) return;
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(quando);
        alarmar(ctx, quando, intentRemedio(ctx, ACAO_AVISAR, r.id, Datas.iso(c), hora, false));
    }

    public static void agendarRepeticao(Context ctx, long id, String data, String hora, long quando) {
        alarmar(ctx, quando, intentRemedio(ctx, ACAO_AVISAR, id, data, hora, true));
    }

    public static void cancelarRepeticao(Context ctx, long id, String hora) {
        cancelar(ctx, intentRemedio(ctx, ACAO_AVISAR, id, "", hora, true));
    }

    /**
     * Marca todos os horários do remédio. Para as horas em "recuperar", se uma dose recente
     * passou sem confirmação, o aviso repetido volta em 1 minuto (ex.: celular reiniciado).
     */
    public static void agendarRemedio(Context ctx, Remedio r, Set<String> recuperar) {
        RemedioDao dao = AppDatabase.get(ctx).remedioDao();
        long agora = System.currentTimeMillis();
        for (String hora : horasDe(r)) {
            agendarProxima(ctx, r, hora);
            if (!r.insistir || !recuperar.contains(hora)) continue;
            // Hoje e, se não houver, ontem
            Calendar dia = Calendar.getInstance();
            for (int i = 0; i < 2; i++) {
                String data = Datas.iso(dia);
                long previsto = Horarios.momento(data, hora);
                if (Horarios.tomaNoDia(r.dias, dia) && previsto <= agora
                        && agora - previsto < Horarios.LIMITE_REPETICAO) {
                    if (dao.contarTomada(r.id, data, hora) == 0) {
                        agendarRepeticao(ctx, r.id, data, hora, agora + 60_000);
                    }
                    break;
                }
                dia.add(Calendar.DAY_OF_MONTH, -1);
            }
        }
    }

    /** Remove alarmes e notificações do remédio (antes de editar ou excluir). */
    public static void cancelarRemedio(Context ctx, Remedio r) {
        for (String hora : horasDe(r)) {
            cancelar(ctx, intentRemedio(ctx, ACAO_AVISAR, r.id, "", hora, false));
            cancelarRepeticao(ctx, r.id, hora);
            Notificacoes.fechar(ctx, chave(r.id, hora));
        }
    }

    // ---------- Anotações ----------

    public static String chaveAnotacao(long id) {
        return "agenda://anotacao/" + id;
    }

    private static Intent intentAnotacao(Context ctx, long id) {
        return new Intent(ctx, AlarmeReceiver.class)
                .setAction(ACAO_AVISAR)
                .setData(Uri.parse(chaveAnotacao(id)))
                .putExtra(EXTRA_ANOTACAO, id);
    }

    /** Um aviso só, na data e hora da anotação, se "Lembrar-me" estiver ligado. */
    public static void agendarAnotacao(Context ctx, Anotacao a) {
        if (!a.lembrar || a.concluida || a.data.isEmpty()) return;
        long quando = Horarios.momento(a.data, a.hora);
        if (quando > System.currentTimeMillis()) {
            alarmar(ctx, quando, intentAnotacao(ctx, a.id));
        }
    }

    public static void cancelarAnotacao(Context ctx, long id) {
        cancelar(ctx, intentAnotacao(ctx, id));
        Notificacoes.fechar(ctx, chaveAnotacao(id));
    }

    // ---------- Atividades ----------

    public static String chaveAtividade(long id) {
        return "agenda://atividade/" + id;
    }

    private static Intent intentAtividade(Context ctx, long id) {
        return new Intent(ctx, AlarmeReceiver.class)
                .setAction(ACAO_AVISAR)
                .setData(Uri.parse(chaveAtividade(id)))
                .putExtra(EXTRA_ATIVIDADE, id);
    }

    /** Devolve true se o aviso ficou marcado. */
    public static boolean agendarAtividade(Context ctx, Atividade a) {
        if (a.concluida || a.avisarAntesMin <= 0) return false;
        long quando = Horarios.momento(a.data, a.hora) - a.avisarAntesMin * 60_000L;
        if (quando <= System.currentTimeMillis()) return false;
        alarmar(ctx, quando, intentAtividade(ctx, a.id));
        return true;
    }

    public static void cancelarAtividade(Context ctx, long id) {
        cancelar(ctx, intentAtividade(ctx, id));
        Notificacoes.fechar(ctx, chaveAtividade(id));
    }

    // ---------- Geral ----------

    public static void reagendarTudo(Context ctx, boolean recuperar) {
        AppDatabase db = AppDatabase.get(ctx);
        for (Remedio r : db.remedioDao().todos()) {
            agendarRemedio(ctx, r, recuperar ? horasDe(r) : new HashSet<>());
        }
        for (Anotacao a : db.anotacaoDao().comLembrete(Datas.iso(Calendar.getInstance()))) {
            agendarAnotacao(ctx, a);
        }
        for (Atividade a : db.atividadeDao().todas()) {
            agendarAtividade(ctx, a);
        }
    }

    private static PendingIntent pendente(Context ctx, Intent i) {
        return PendingIntent.getBroadcast(ctx, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void alarmar(Context ctx, long quando, Intent i) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        PendingIntent pi = pendente(ctx, i);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()) {
            // Alarme de relógio: toca na hora mesmo com o celular em economia de energia.
            PendingIntent abrir = PendingIntent.getActivity(ctx, 0,
                    new Intent(ctx, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(quando, abrir), pi);
        } else {
            // Sem permissão de alarme exato: pode atrasar alguns minutos.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, quando, pi);
        }
    }

    private static void cancelar(Context ctx, Intent i) {
        ctx.getSystemService(AlarmManager.class).cancel(pendente(ctx, i));
    }
}
