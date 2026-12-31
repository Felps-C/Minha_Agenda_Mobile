package com.minhaagenda.app;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

/** Monta e mostra as notificações. */
public final class Notificacoes {

    private static final String CANAL = "lembretes";
    private static final int ID = 1; // a "chave" (tag) é o que diferencia cada uma

    private Notificacoes() {
    }

    public static void criarCanal(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL, "Lembretes", NotificationManager.IMPORTANCE_HIGH);
            canal.enableVibration(true);
            ctx.getSystemService(NotificationManager.class).createNotificationChannel(canal);
        }
    }

    public static void remedio(Context ctx, Remedio r, String data, String hora, boolean repeticao) {
        String titulo = repeticao ? "Você já tomou " + r.nome + "?" : "Hora de tomar " + r.nome;
        StringBuilder texto = new StringBuilder("Previsto para as " + hora);
        for (String parte : new String[]{r.dose, r.quantidade, r.instrucao}) {
            if (parte != null && !parte.isEmpty()) texto.append(" · ").append(parte);
        }

        NotificationCompat.Builder b = base(ctx, titulo, texto.toString(), true)
                .addAction(0, "Já tomei", botao(ctx, Agendador.ACAO_TOMEI, r.id, data, hora))
                .addAction(0, "Lembrar em 10 min", botao(ctx, Agendador.ACAO_ADIAR, r.id, data, hora));
        mostrar(ctx, Agendador.chave(r.id, hora), b);
    }

    public static void anotacao(Context ctx, Anotacao a) {
        String texto = a.hora + " · " + Tipo.de(a.tipo).rotulo;
        mostrar(ctx, Agendador.chaveAnotacao(a.id), base(ctx, a.titulo, texto, false));
    }

    public static String antecedencia(int minutos) {
        if (minutos <= 0) return "Sem aviso antes da entrega";
        if (minutos == 60) return "Aviso 1 hora antes";
        if (minutos < 1440) return "Aviso " + minutos / 60 + " horas antes";
        return minutos == 1440 ? "Aviso 1 dia antes" : "Aviso " + minutos / 1440 + " dias antes";
    }

    public static void atividade(Context ctx, Atividade a) {
        String texto = a.disciplina.isEmpty()
                ? "A atividade " + a.titulo + " está próxima de ser entregue."
                : "A atividade de " + a.disciplina + " está próxima de ser entregue.";
        // Ao tocar: abre o detalhe, e o "voltar" leva para Acadêmicas.
        Intent lista = new Intent(ctx, MainActivity.class)
                .putExtra(MainActivity.EXTRA_ACADEMICAS, true)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        Intent detalhe = new Intent(ctx, DetalheAtividadeActivity.class)
                .setData(Uri.parse(Agendador.chaveAtividade(a.id)))
                .putExtra(DetalheAtividadeActivity.EXTRA_ID, a.id);
        NotificationCompat.Builder b = base(ctx, "Atividade próxima da entrega", texto, false)
                .setContentIntent(PendingIntent.getActivities(ctx, 0, new Intent[]{lista, detalhe},
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
        mostrar(ctx, Agendador.chaveAtividade(a.id), b);
    }

    public static void fechar(Context ctx, String chave) {
        NotificationManagerCompat.from(ctx).cancel(chave, ID);
    }

    private static NotificationCompat.Builder base(Context ctx, String titulo, String texto,
                                                   boolean autocuidado) {
        Intent abrir = new Intent(ctx, MainActivity.class)
                .setData(Uri.parse("agenda://abrir/" + autocuidado))
                .putExtra(MainActivity.EXTRA_AUTOCUIDADO, autocuidado)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return new NotificationCompat.Builder(ctx, CANAL)
                .setSmallIcon(R.drawable.ic_comprimido)
                .setColor(ctx.getColor(R.color.roxo_principal))
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(texto))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(PendingIntent.getActivity(ctx, 0, abrir,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE));
    }

    private static PendingIntent botao(Context ctx, String acao, long id, String data, String hora) {
        return PendingIntent.getBroadcast(ctx, 0,
                Agendador.intentRemedio(ctx, acao, id, data, hora, false),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static void mostrar(Context ctx, String chave, NotificationCompat.Builder b) {
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        criarCanal(ctx);
        NotificationManagerCompat.from(ctx).notify(chave, ID, b.build());
    }
}
