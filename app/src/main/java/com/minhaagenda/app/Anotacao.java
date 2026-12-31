package com.minhaagenda.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "anotacoes")
public class Anotacao {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public String titulo;
    public String descricao;

    /** Nome do enum Tipo, ex.: "TRABALHO" */
    public String tipo;

    /** Formato aaaa-mm-dd */
    public String data;

    /** Formato hh:mm */
    public String hora;

    public boolean lembrar;

    // Só para Entretenimento. Nesses itens, data e hora podem ficar vazias ("Sem data").
    /** Nome do enum Categoria, ou null. */
    public String categoria;
    public String local;
    public boolean concluida;
}
