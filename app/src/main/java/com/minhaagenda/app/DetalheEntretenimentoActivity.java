package com.minhaagenda.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class DetalheEntretenimentoActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private AnotacaoDao dao;
    private Anotacao item;

    static void alternarConcluido(Context ctx, Anotacao a) {
        a.concluida = !a.concluida;
        AppDatabase.get(ctx).anotacaoDao().atualizar(a);
        Agendador.cancelarAnotacao(ctx, a.id);
        Agendador.agendarAnotacao(ctx, a); // ignora se estiver concluído
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe_entretenimento);
        dao = AppDatabase.get(this).anotacaoDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_voltar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("Entretenimento");
        toolbar.getMenu().add(Menu.NONE, 1, Menu.NONE, "Editar").setOnMenuItemClickListener(i -> {
            startActivity(new Intent(this, NovaAnotacaoActivity.class)
                    .putExtra(NovaAnotacaoActivity.EXTRA_ID, item.id));
            return true;
        });
        toolbar.getMenu().add(Menu.NONE, 2, Menu.NONE, "Excluir").setOnMenuItemClickListener(i -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Excluir item?")
                    .setMessage("Essa ação não pode ser desfeita.")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Excluir", (d, w) -> {
                        Agendador.cancelarAnotacao(this, item.id);
                        dao.excluir(item);
                        finish();
                    })
                    .show();
            return true;
        });
        if (toolbar.getOverflowIcon() != null) {
            toolbar.getOverflowIcon().setTint(getColor(R.color.branco));
        }

        findViewById(R.id.sw_lembrar).setOnClickListener(v -> {
            item.lembrar = ((SwitchMaterial) v).isChecked();
            dao.atualizar(item);
            Agendador.cancelarAnotacao(this, item.id);
            Agendador.agendarAnotacao(this, item);
        });
        findViewById(R.id.btn_concluir).setOnClickListener(v -> {
            alternarConcluido(this, item);
            if (item.concluida) finish();
            else mostrar();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        item = dao.buscar(getIntent().getLongExtra(EXTRA_ID, -1));
        // Se o tipo foi trocado na edição, esta tela não se aplica mais.
        if (item == null || Tipo.de(item.tipo) != Tipo.ENTRETENIMENTO) finish();
        else mostrar();
    }

    private void mostrar() {
        ((TextView) findViewById(R.id.tv_categoria)).setText(Categoria.rotuloDe(item.categoria));
        ((TextView) findViewById(R.id.tv_titulo)).setText(item.titulo);
        ((TextView) findViewById(R.id.tv_quando)).setText(Categoria.quando(item));
        preencher(R.id.tv_local, R.id.tv_local, item.local);
        preencher(R.id.tv_notas, R.id.cartao_notas, item.descricao);
        findViewById(R.id.cartao_lembrete)
                .setVisibility(item.data.isEmpty() ? View.GONE : View.VISIBLE);
        ((SwitchMaterial) findViewById(R.id.sw_lembrar)).setChecked(item.lembrar);
        ((Button) findViewById(R.id.btn_concluir))
                .setText(item.concluida ? "Reabrir" : "Marcar como concluído");
    }

    private void preencher(int texto, int bloco, String valor) {
        boolean tem = valor != null && !valor.isEmpty();
        ((TextView) findViewById(texto)).setText(tem ? valor : "");
        findViewById(bloco).setVisibility(tem ? View.VISIBLE : View.GONE);
    }
}
