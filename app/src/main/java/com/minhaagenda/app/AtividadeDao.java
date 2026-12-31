package com.minhaagenda.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AtividadeDao {

    @Insert
    long inserir(Atividade a);

    @Update
    void atualizar(Atividade a);

    @Delete
    void excluir(Atividade a);

    @Query("SELECT * FROM atividades WHERE id = :id")
    Atividade buscar(long id);

    @Query("SELECT * FROM atividades ORDER BY data, hora")
    List<Atividade> todas();

    @Query("SELECT * FROM atividades WHERE data BETWEEN :inicio AND :fim ORDER BY data, hora")
    List<Atividade> doPeriodo(String inicio, String fim);

    @Query("SELECT DISTINCT disciplina FROM atividades WHERE disciplina != '' ORDER BY disciplina")
    List<String> disciplinas();

    @Insert
    void inserirParte(Parte p);

    @Update
    void atualizarParte(Parte p);

    @Delete
    void excluirParte(Parte p);

    @Query("SELECT * FROM partes WHERE atividadeId = :atividadeId ORDER BY id")
    List<Parte> partes(long atividadeId);

    @Query("DELETE FROM partes WHERE atividadeId = :atividadeId")
    void excluirPartes(long atividadeId);
}
