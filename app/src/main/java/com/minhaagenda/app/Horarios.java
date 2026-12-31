package com.minhaagenda.app;

import java.util.Calendar;

/** Contas de horário dos avisos. Java puro, sem Android. */
public final class Horarios {

    /** Depois desse tempo sem confirmação o aviso para de repetir. */
    public static final long LIMITE_REPETICAO = 12L * 60 * 60 * 1000;

    private Horarios() {
    }

    /** Momento, em milissegundos, de um dia "aaaa-mm-dd" numa hora "hh:mm". */
    public static long momento(String data, String hora) {
        return momento(Datas.deIso(data), hora);
    }

    private static long momento(Calendar dia, String hora) {
        String[] p = hora.split(":");
        Calendar c = (Calendar) dia.clone();
        c.set(Calendar.HOUR_OF_DAY, Integer.parseInt(p[0]));
        c.set(Calendar.MINUTE, Integer.parseInt(p[1]));
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    /** dias: 7 caracteres, domingo a sábado. */
    public static boolean tomaNoDia(String dias, Calendar dia) {
        int i = dia.get(Calendar.DAY_OF_WEEK) - 1;
        return dias != null && dias.length() > i && dias.charAt(i) == '1';
    }

    /** Próxima vez (depois de "agora") em que o remédio é tomado nessa hora, ou -1. */
    public static long proxima(String hora, String dias, long agora) {
        Calendar dia = Calendar.getInstance();
        dia.setTimeInMillis(agora);
        dia.set(Calendar.HOUR_OF_DAY, 12);
        for (int i = 0; i <= 7; i++) {
            if (tomaNoDia(dias, dia)) {
                long quando = momento(dia, hora);
                if (quando > agora) return quando;
            }
            dia.add(Calendar.DAY_OF_MONTH, 1);
        }
        return -1;
    }
}
