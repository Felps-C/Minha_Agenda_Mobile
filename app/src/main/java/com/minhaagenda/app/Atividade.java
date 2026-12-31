package com.minhaagenda.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "atividades")
public class Atividade {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String titulo;
    public String disciplina;

    /** Entrega: aaaa-mm-dd e hh:mm */
    public String data;
    public String hora;

    public String descricao;

    /** Minutos antes da entrega para avisar; 0 = sem aviso. */
    public int avisarAntesMin;

    public boolean concluida;
}
