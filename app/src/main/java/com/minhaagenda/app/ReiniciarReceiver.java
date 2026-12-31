package com.minhaagenda.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** O Android apaga os alarmes ao reiniciar; aqui eles são marcados de novo. */
public class ReiniciarReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context ctx, Intent i) {
        String acao = i.getAction();
        if (Intent.ACTION_BOOT_COMPLETED.equals(acao)
                || Intent.ACTION_MY_PACKAGE_REPLACED.equals(acao)
                || Intent.ACTION_TIME_CHANGED.equals(acao)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(acao)
                || "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED".equals(acao)) {
            Agendador.reagendarTudo(ctx, true);
        }
    }
}
