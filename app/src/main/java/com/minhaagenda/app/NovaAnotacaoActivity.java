package com.minhaagenda.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.Calendar;

/** Tela para criar, editar e excluir uma anotação. */
public class NovaAnotacaoActivity extends AppCompatActivity {

    public static final String EXTRA_DATA = "data";   // aaaa-mm-dd (nova anotação)
    public static final String EXTRA_ID = "id";       // id (editar)

    public static final String EXTRA_TIPO = "tipo";
    public static final String EXTRA_CATEGORIA = "categoria";

    private ChipGroup grupoCategoria;
    private EditText etLocal;
    private CheckBox cbSemData;
    private ChipGroup grupoTipo;
    private EditText etTitulo;
    private EditText etData;
    private EditText etHora;
    private EditText etDescricao;
    private SwitchMaterial swLembrar;

    private Calendar data = Calendar.getInstance();
    private String hora = "09:00";
    private Anotacao editando;
    private AnotacaoDao dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nova_anotacao);
        dao = AppDatabase.get(this).anotacaoDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_voltar);
        toolbar.setNavigationOnClickListener(v -> finish());

        grupoTipo = findViewById(R.id.grupo_tipo);
        etTitulo = findViewById(R.id.et_titulo);
        etData = findViewById(R.id.et_data);
        etHora = findViewById(R.id.et_hora);
        etDescricao = findViewById(R.id.et_descricao);
        swLembrar = findViewById(R.id.sw_lembrar);

        grupoCategoria = findViewById(R.id.grupo_categoria);
        etLocal = findViewById(R.id.et_local);
        cbSemData = findViewById(R.id.cb_sem_data);

        criarChipsDeTipo();
        for (Categoria c : Categoria.values()) {
            Chip chip = Estilo.chip(this, c.rotulo, getColor(R.color.roxo_principal));
            chip.setTag(c);
            grupoCategoria.addView(chip);
        }

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        Tipo tipoInicial = Tipo.TRABALHO;
        if (id != -1) {
            editando = dao.buscar(id);
        }
        if (editando != null) {
            toolbar.setTitle("Editar anotação");
            etTitulo.setText(editando.titulo);
            etDescricao.setText(editando.descricao);
            swLembrar.setChecked(editando.lembrar);
            if (!editando.data.isEmpty()) {
                data = Datas.deIso(editando.data);
                hora = editando.hora;
            }
            tipoInicial = Tipo.de(editando.tipo);
            etLocal.setText(editando.local);
            marcarCategoria(editando.categoria);
            if (editando.data.isEmpty()) {
                cbSemData.setChecked(true);
                data = Calendar.getInstance();
                hora = "20:00";
            }
            findViewById(R.id.btn_excluir).setVisibility(View.VISIBLE);
        } else {
            toolbar.setTitle("Nova anotação");
            String dataExtra = getIntent().getStringExtra(EXTRA_DATA);
            if (dataExtra != null) {
                data = Datas.deIso(dataExtra);
            }
        }
        if (editando == null) {
            String tipoExtra = getIntent().getStringExtra(EXTRA_TIPO);
            if (tipoExtra != null) tipoInicial = Tipo.de(tipoExtra);
            marcarCategoria(getIntent().getStringExtra(EXTRA_CATEGORIA));
        }
        marcarTipo(tipoInicial);
        grupoTipo.setOnCheckedChangeListener((g, id2) -> atualizarCamposDoTipo());
        cbSemData.setOnCheckedChangeListener((b, marcado) -> atualizarCamposDoTipo());
        atualizarCamposDoTipo();
        atualizarCamposDeDataEHora();

        etData.setOnClickListener(v -> new DatePickerDialog(this, (view, a, m, d) -> {
            data.set(a, m, d);
            atualizarCamposDeDataEHora();
        }, data.get(Calendar.YEAR), data.get(Calendar.MONTH), data.get(Calendar.DAY_OF_MONTH)).show());

        etHora.setOnClickListener(v -> {
            String[] p = hora.split(":");
            new TimePickerDialog(this, (view, h, min) -> {
                hora = Datas.hora(h, min);
                atualizarCamposDeDataEHora();
            }, Integer.parseInt(p[0]), Integer.parseInt(p[1]), true).show();
        });

        findViewById(R.id.btn_salvar).setOnClickListener(v -> salvar());
        findViewById(R.id.btn_excluir).setOnClickListener(v -> confirmarExclusao());
    }

    private void criarChipsDeTipo() {
        float dp = getResources().getDisplayMetrics().density;
        for (Tipo t : Tipo.values()) {
            Chip chip = Estilo.chip(this, t.rotulo, getColor(t.cor));
            chip.setTag(t);
            // Bolinha com a cor do tipo (branca quando escolhido)
            GradientDrawable ponto = new GradientDrawable();
            ponto.setShape(GradientDrawable.OVAL);
            ponto.setColor(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                    new int[]{getColor(R.color.branco), getColor(t.cor)}));
            chip.setChipIcon(ponto);
            chip.setChipIconSize(8 * dp);
            chip.setChipIconVisible(true);
            chip.setChipStartPadding(10 * dp);
            grupoTipo.addView(chip);
        }
    }

    private void marcarTipo(Tipo tipo) {
        for (int i = 0; i < grupoTipo.getChildCount(); i++) {
            Chip chip = (Chip) grupoTipo.getChildAt(i);
            if (chip.getTag() == tipo) {
                chip.setChecked(true);
                return;
            }
        }
    }

    private Tipo tipoEscolhido() {
        Chip chip = grupoTipo.findViewById(grupoTipo.getCheckedChipId());
        return chip != null ? (Tipo) chip.getTag() : Tipo.TRABALHO;
    }

    private void marcarCategoria(String nome) {
        for (int i = 0; i < grupoCategoria.getChildCount(); i++) {
            Chip chip = (Chip) grupoCategoria.getChildAt(i);
            if (((Categoria) chip.getTag()).name().equals(nome)) chip.setChecked(true);
        }
    }

    /** Categoria, local e "sem data" só aparecem em Entretenimento. */
    private void atualizarCamposDoTipo() {
        boolean lazer = tipoEscolhido() == Tipo.ENTRETENIMENTO;
        boolean semData = lazer && cbSemData.isChecked();
        findViewById(R.id.bloco_entretenimento).setVisibility(lazer ? View.VISIBLE : View.GONE);
        findViewById(R.id.linha_data).setVisibility(semData ? View.GONE : View.VISIBLE);
        findViewById(R.id.cartao_lembrete).setVisibility(semData ? View.GONE : View.VISIBLE);
    }

    private void atualizarCamposDeDataEHora() {
        etData.setText(Datas.formatar(data));
        etHora.setText(hora);
    }

    private void salvar() {
        String titulo = etTitulo.getText() == null ? "" : etTitulo.getText().toString().trim();
        if (titulo.isEmpty()) {
            etTitulo.setError("Escreva um título");
            etTitulo.requestFocus();
            return;
        }
        Anotacao a = editando != null ? editando : new Anotacao();
        a.titulo = titulo;
        a.descricao = etDescricao.getText() == null ? "" : etDescricao.getText().toString().trim();
        a.tipo = tipoEscolhido().name();
        a.data = Datas.iso(data);
        a.hora = hora;
        a.lembrar = swLembrar.isChecked();
        if (tipoEscolhido() == Tipo.ENTRETENIMENTO) {
            Chip c = grupoCategoria.findViewById(grupoCategoria.getCheckedChipId());
            a.categoria = c != null ? ((Categoria) c.getTag()).name() : null;
            a.local = etLocal.getText().toString().trim();
            if (cbSemData.isChecked()) {
                a.data = "";
                a.hora = "";
                a.lembrar = false;
            }
        } else {
            a.categoria = null;
            a.local = null;
            a.concluida = false;
        }

        if (editando != null) {
            dao.atualizar(a);
            Agendador.cancelarAnotacao(this, a.id);
        } else {
            a.id = dao.inserir(a);
        }
        Agendador.agendarAnotacao(this, a);
        finish();
    }

    private void confirmarExclusao() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Excluir anotação?")
                .setMessage("Essa ação não pode ser desfeita.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> {
                    Agendador.cancelarAnotacao(this, editando.id);
                    dao.excluir(editando);
                    finish();
                })
                .show();
    }
}
