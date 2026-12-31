package com.minhaagenda.app;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/** Mostra uma atividade, marca as partes e conclui. */
public class DetalheAtividadeActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private AtividadeDao dao;
    private Atividade atividade;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalhe_atividade);
        dao = AppDatabase.get(this).atividadeDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_voltar);
        toolbar.setNavigationOnClickListener(v -> finish());
        toolbar.setTitle("Atividade");
        toolbar.getMenu().add(Menu.NONE, 1, Menu.NONE, "Editar").setOnMenuItemClickListener(i -> {
            startActivity(new Intent(this, NovaAtividadeActivity.class)
                    .putExtra(NovaAtividadeActivity.EXTRA_ID, atividade.id));
            return true;
        });
        toolbar.getMenu().add(Menu.NONE, 2, Menu.NONE, "Excluir").setOnMenuItemClickListener(i -> {
            confirmarExclusao();
            return true;
        });

        // Os três pontinhos em branco, sobre a barra roxa.
        if (toolbar.getOverflowIcon() != null) {
            toolbar.getOverflowIcon().setTint(getColor(R.color.branco));
        }

        findViewById(R.id.btn_adicionar_parte).setOnClickListener(v -> novaParte());
        findViewById(R.id.btn_concluir).setOnClickListener(v -> {
            atividade.concluida = !atividade.concluida;
            dao.atualizar(atividade);
            Agendador.cancelarAtividade(this, atividade.id);
            Agendador.agendarAtividade(this, atividade); // ignora se estiver concluída
            if (atividade.concluida) finish();
            else mostrar();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atividade = dao.buscar(getIntent().getLongExtra(EXTRA_ID, -1));
        if (atividade == null) finish();
        else mostrar();
    }

    private void mostrar() {
        ((TextView) findViewById(R.id.tv_disciplina)).setText(atividade.disciplina);
        findViewById(R.id.tv_disciplina).setVisibility(
                atividade.disciplina.isEmpty() ? View.GONE : View.VISIBLE);
        Academico.selo(findViewById(R.id.tv_selo), atividade);
        ((TextView) findViewById(R.id.tv_titulo)).setText(atividade.titulo);
        ((TextView) findViewById(R.id.tv_entrega)).setText(Academico.entrega(atividade));
        ((TextView) findViewById(R.id.tv_aviso))
                .setText(Notificacoes.antecedencia(atividade.avisarAntesMin));
        ((TextView) findViewById(R.id.tv_descricao)).setText(atividade.descricao);
        findViewById(R.id.cartao_descricao).setVisibility(
                atividade.descricao.isEmpty() ? View.GONE : View.VISIBLE);
        ((Button) findViewById(R.id.btn_concluir))
                .setText(atividade.concluida ? "Reabrir atividade" : "Concluir atividade");

        List<Parte> partes = dao.partes(atividade.id);
        ProgressBar barra = findViewById(R.id.barra);
        Academico.progresso(barra, findViewById(R.id.tv_partes), partes);

        LinearLayout lista = findViewById(R.id.lista_partes);
        lista.removeAllViews();
        for (int i = 0; i < partes.size(); i++) {
            Parte p = partes.get(i);
            View linha = LayoutInflater.from(this).inflate(R.layout.item_parte, lista, false);
            TextView texto = linha.findViewById(R.id.tv_parte);
            texto.setText(p.titulo);
            if (p.feita) {
                texto.setPaintFlags(texto.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                texto.setTextColor(getColor(R.color.texto_apagado));
            }
            ((TextView) linha.findViewById(R.id.tv_numero_parte)).setText("Parte " + (i + 1));
            ImageView check = linha.findViewById(R.id.img_check);
            check.setBackgroundResource(p.feita ? R.drawable.bg_parte_feita : R.drawable.bg_parte_vazia);
            check.setImageResource(p.feita ? R.drawable.ic_salvar : 0);
            linha.setContentDescription(p.titulo + (p.feita ? ", feita" : ", pendente"));
            linha.setOnClickListener(v -> {
                p.feita = !p.feita;
                dao.atualizarParte(p);
                mostrar();
            });
            lista.addView(linha);
        }
    }

    private void novaParte() {
        EditText campo = new EditText(this);
        campo.setHint("O que fazer nesta parte");
        new MaterialAlertDialogBuilder(this)
                .setTitle("Adicionar parte")
                .setView(campo)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Adicionar", (d, w) -> {
                    String titulo = campo.getText().toString().trim();
                    if (titulo.isEmpty()) return;
                    Parte p = new Parte();
                    p.atividadeId = atividade.id;
                    p.titulo = titulo;
                    dao.inserirParte(p);
                    mostrar();
                })
                .show();
    }

    private void confirmarExclusao() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Excluir atividade?")
                .setMessage("Essa ação não pode ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> {
                    Agendador.cancelarAtividade(this, atividade.id);
                    dao.excluirPartes(atividade.id);
                    dao.excluir(atividade);
                    finish();
                })
                .show();
    }
}
