package com.minhaagenda.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Registro de que um remédio foi tomado em um dia e horário. */
@Entity(tableName = "tomadas")
public class Tomada {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long remedioId;

    /** aaaa-mm-dd */
    public String data;

    /** Horário previsto, hh:mm */
    public String hora;

    /** Momento em que o usuário confirmou (milissegundos). */
    public long tomadoEm;
}
