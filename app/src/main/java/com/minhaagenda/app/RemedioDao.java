package com.minhaagenda.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface RemedioDao {

    @Insert
    long inserir(Remedio remedio);

    @Update
    void atualizar(Remedio remedio);

    @Delete
    void excluir(Remedio remedio);

    @Query("SELECT * FROM remedios WHERE id = :id")
    Remedio buscar(long id);

    @Query("SELECT * FROM remedios ORDER BY nome")
    List<Remedio> todos();

    @Query("SELECT * FROM tomadas WHERE data = :data")
    List<Tomada> tomadasDoDia(String data);

    @Insert
    long inserirTomada(Tomada tomada);

    @Query("DELETE FROM tomadas WHERE remedioId = :remedioId AND data = :data AND hora = :hora")
    void excluirTomada(long remedioId, String data, String hora);

    @Query("DELETE FROM tomadas WHERE remedioId = :remedioId")
    void excluirTomadasDoRemedio(long remedioId);

    @Query("SELECT COUNT(*) FROM tomadas WHERE remedioId = :remedioId AND data = :data AND hora = :hora")
    int contarTomada(long remedioId, String data, String hora);
}
