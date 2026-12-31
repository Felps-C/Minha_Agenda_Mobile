package com.minhaagenda.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface AnotacaoDao {

    @Insert
    long inserir(Anotacao anotacao);

    @Update
    void atualizar(Anotacao anotacao);

    @Delete
    void excluir(Anotacao anotacao);

    @Query("SELECT * FROM anotacoes WHERE id = :id")
    Anotacao buscar(long id);

    @Query("SELECT * FROM anotacoes WHERE data = :data ORDER BY hora")
    List<Anotacao> doDia(String data);

    @Query("SELECT * FROM anotacoes WHERE data >= :inicio AND data <= :fim")
    List<Anotacao> doPeriodo(String inicio, String fim);

    @Query("SELECT * FROM anotacoes WHERE lembrar = 1 AND data >= :hoje")
    List<Anotacao> comLembrete(String hoje);

    @Query("SELECT * FROM anotacoes WHERE tipo = 'ENTRETENIMENTO' ORDER BY concluida, data, hora, titulo")
    List<Anotacao> entretenimento();
}
