package com.minhaagenda.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "remedios")
public class Remedio {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String nome;
    public String dose;
    public String quantidade;

    /** Ex.: "Após a refeição" (pode ser vazio) */
    public String instrucao;

    /** Horários separados por vírgula, ex.: "08:00,14:00" */
    public String horarios;

    /** 7 caracteres, domingo a sábado, "1" = toma nesse dia. Ex.: "1111111" */
    public String dias;

    /** Se for true, avisa de novo até o usuário confirmar. */
    public boolean insistir;

    /** Intervalo entre os avisos repetidos, em minutos. */
    public int intervaloMin;
}
