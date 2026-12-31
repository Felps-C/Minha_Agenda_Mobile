package com.minhaagenda.app;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Anotacao.class, Remedio.class, Tomada.class,
        Atividade.class, Parte.class}, version = 4, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instancia;

    public abstract AnotacaoDao anotacaoDao();

    public abstract RemedioDao remedioDao();

    // Ao mudar a estrutura do banco: aumente "version" e crie aqui uma nova Migration.
    // Assim os dados do celular nunca são apagados.
    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `remedios` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`nome` TEXT, `dose` TEXT, `quantidade` TEXT, `instrucao` TEXT, `horarios` TEXT, "
                    + "`dias` TEXT, `insistir` INTEGER NOT NULL, `intervaloMin` INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS `tomadas` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`remedioId` INTEGER NOT NULL, `data` TEXT, `hora` TEXT, `tomadoEm` INTEGER NOT NULL)");
        }
    };

    private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `atividades` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`titulo` TEXT, `disciplina` TEXT, `data` TEXT, `hora` TEXT, `descricao` TEXT, "
                    + "`avisarAntesMin` INTEGER NOT NULL, `concluida` INTEGER NOT NULL)");
            db.execSQL("CREATE TABLE IF NOT EXISTS `partes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`atividadeId` INTEGER NOT NULL, `titulo` TEXT, `feita` INTEGER NOT NULL)");
        }
    };

    private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE `anotacoes` ADD COLUMN `categoria` TEXT");
            db.execSQL("ALTER TABLE `anotacoes` ADD COLUMN `local` TEXT");
            db.execSQL("ALTER TABLE `anotacoes` ADD COLUMN `concluida` INTEGER NOT NULL DEFAULT 0");
        }
    };

    public abstract AtividadeDao atividadeDao();

    public static AppDatabase get(Context context) {
        if (instancia == null) {
            synchronized (AppDatabase.class) {
                if (instancia == null) {
                    instancia = Room.databaseBuilder(
                                    context.getApplicationContext(), AppDatabase.class, "agenda.db")
                            // Banco pequeno e de uso pessoal: consultas rápidas na tela principal.
                            .allowMainThreadQueries()
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                            .build();
                }
            }
        }
        return instancia;
    }
}
