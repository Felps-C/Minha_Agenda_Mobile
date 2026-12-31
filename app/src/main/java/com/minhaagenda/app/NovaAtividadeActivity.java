package com.minhaagenda.app;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/** Cria ou edita uma atividade e as suas partes. */
public class NovaAtividadeActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";
    public static final String EXTRA_DATA = "data";

    private static final int[] AVISOS = {60, 180, 1440, 2880};
    private static final String[] ROTULOS = {"1 hora", "3 horas", "1 dia", "2 dias"};

    private AtividadeDao dao;
    private Atividade editando;
    private final List<Parte> removidas = new ArrayList<>();
    private Calendar data = Calendar.getInstance();
    private String hora = "23:59";

    private EditText etTitulo, etData, etHora, etDescricao;
    private AutoCompleteTextView etDisciplina;
    private LinearLayout partes;
    private ChipGroup grupoAviso;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nova_atividade);
        dao = AppDatabase.get(this).atividadeDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_voltar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etTitulo = findViewById(R.id.et_titulo);
        etDisciplina = findViewById(R.id.et_disciplina);
        etData = findViewById(R.id.et_data);
        etHora = findViewById(R.id.et_hora);
        etDescricao = findViewById(R.id.et_descricao);
        partes = findViewById(R.id.lista_partes);
        grupoAviso = findViewById(R.id.grupo_aviso);

        // Sugere as matérias já usadas; dá para digitar uma nova.
        etDisciplina.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, dao.disciplinas()));
        etDisciplina.setThreshold(0);
        etDisciplina.setOnClickListener(v -> etDisciplina.showDropDown());

        for (int i = 0; i < AVISOS.length; i++) {
            Chip chip = Estilo.chip(this, ROTULOS[i], getColor(R.color.roxo_principal));
            chip.setTag(AVISOS[i]);
            grupoAviso.addView(chip);
        }

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id != -1) editando = dao.buscar(id);
        int aviso = 1440;
        if (editando != null) {
            toolbar.setTitle("Editar atividade");
            etTitulo.setText(editando.titulo);
            etDisciplina.setText(editando.disciplina, false);
            etDescricao.setText(editando.descricao);
            data = Datas.deIso(editando.data);
            hora = editando.hora;
            aviso = editando.avisarAntesMin;
            for (Parte p : dao.partes(editando.id)) adicionarLinha(p);
        } else {
            toolbar.setTitle("Nova atividade");
            String extra = getIntent().getStringExtra(EXTRA_DATA);
            if (extra != null) data = Datas.deIso(extra);
        }
        for (int i = 0; i < grupoAviso.getChildCount(); i++) {
            Chip chip = (Chip) grupoAviso.getChildAt(i);
            if ((int) chip.getTag() == aviso) chip.setChecked(true);
        }
        atualizarCampos();

        etData.setOnClickListener(v -> new DatePickerDialog(this, (view, a, m, d) -> {
            data.set(a, m, d);
            atualizarCampos();
        }, data.get(Calendar.YEAR), data.get(Calendar.MONTH), data.get(Calendar.DAY_OF_MONTH)).show());
        etHora.setOnClickListener(v -> {
            String[] p = hora.split(":");
            new TimePickerDialog(this, (view, h, m) -> {
                hora = Datas.hora(h, m);
                atualizarCampos();
            }, Integer.parseInt(p[0]), Integer.parseInt(p[1]), true).show();
        });
        findViewById(R.id.btn_adicionar_parte).setOnClickListener(v -> {
            adicionarLinha(new Parte()).requestFocus();
        });
        findViewById(R.id.btn_salvar).setOnClickListener(v -> salvar());
    }

    private EditText adicionarLinha(Parte p) {
        View linha = LayoutInflater.from(this).inflate(R.layout.item_parte_edicao, partes, false);
        CheckBox feita = linha.findViewById(R.id.cb_feita);
        EditText texto = linha.findViewById(R.id.et_parte);
        // Várias linhas têm o mesmo id: não deixar o Android restaurar uma sobre a outra.
        feita.setSaveEnabled(false);
        texto.setSaveEnabled(false);
        feita.setChecked(p.feita);
        texto.setText(p.titulo);
        linha.setTag(p);
        linha.findViewById(R.id.btn_remover).setOnClickListener(v -> {
            if (p.id != 0) removidas.add(p);
            partes.removeView(linha);
        });
        partes.addView(linha);
        return texto;
    }

    private void atualizarCampos() {
        etData.setText(Datas.formatar(data));
        etHora.setText(hora);
    }

    private void salvar() {
        String titulo = etTitulo.getText().toString().trim();
        if (titulo.isEmpty()) {
            etTitulo.setError("Escreva um título");
            etTitulo.requestFocus();
            return;
        }
        Atividade a = editando != null ? editando : new Atividade();
        a.titulo = titulo;
        a.disciplina = etDisciplina.getText().toString().trim();
        a.descricao = etDescricao.getText().toString().trim();
        a.data = Datas.iso(data);
        a.hora = hora;
        Chip marcado = grupoAviso.findViewById(grupoAviso.getCheckedChipId());
        a.avisarAntesMin = marcado != null ? (int) marcado.getTag() : 0;

        if (editando != null) {
            dao.atualizar(a);
            Agendador.cancelarAtividade(this, a.id);
        } else {
            a.id = dao.inserir(a);
        }

        for (Parte p : removidas) dao.excluirParte(p);
        for (int i = 0; i < partes.getChildCount(); i++) {
            View linha = partes.getChildAt(i);
            Parte p = (Parte) linha.getTag();
            p.titulo = ((EditText) linha.findViewById(R.id.et_parte)).getText().toString().trim();
            p.feita = ((CheckBox) linha.findViewById(R.id.cb_feita)).isChecked();
            p.atividadeId = a.id;
            if (p.titulo.isEmpty()) {
                if (p.id != 0) dao.excluirParte(p);
            } else if (p.id != 0) {
                dao.atualizarParte(p);
            } else {
                dao.inserirParte(p);
            }
        }

        if (!Agendador.agendarAtividade(this, a) && !a.concluida && a.avisarAntesMin > 0) {
            Toast.makeText(this, "O horário desse aviso já passou, então não haverá notificação.",
                    Toast.LENGTH_LONG).show();
        }
        finish();
    }
}
