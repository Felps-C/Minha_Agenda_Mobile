package com.minhaagenda.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "partes")
public class Parte {

    @PrimaryKey(autoGenerate = true)
    public long id;

    public long atividadeId;
    public String titulo;
    public boolean feita;
}
