package com.minhaagenda.app;

import android.app.TimePickerDialog;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.switchmaterial.SwitchMaterial;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Tela para cadastrar, editar e excluir um remédio. */
public class NovoRemedioActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id";

    private static final String[] INSTRUCOES =
            {"Em jejum", "Antes da refeição", "Após a refeição", "Antes de dormir"};
    private static final int[] INTERVALOS = {5, 10, 15};
    private static final String LETRAS_DIAS = "DSTQQSS";

    private final List<String> horarios = new ArrayList<>();
    private final boolean[] dias = {true, true, true, true, true, true, true};
    private final TextView[] botoesDias = new TextView[7];

    private EditText etNome;
    private EditText etDose;
    private EditText etQuantidade;
    private ChipGroup chipsHorarios;
    private ChipGroup grupoInstrucao;
    private ChipGroup grupoIntervalo;
    private SwitchMaterial swInsistir;
    private View blocoIntervalo;

    private Remedio editando;
    private RemedioDao dao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novo_remedio);
        dao = AppDatabase.get(this).remedioDao();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(R.drawable.ic_voltar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etNome = findViewById(R.id.et_nome);
        etDose = findViewById(R.id.et_dose);
        etQuantidade = findViewById(R.id.et_quantidade);
        chipsHorarios = findViewById(R.id.chips_horarios);
        grupoInstrucao = findViewById(R.id.grupo_instrucao);
        grupoIntervalo = findViewById(R.id.grupo_intervalo);
        swInsistir = findViewById(R.id.sw_insistir);
        blocoIntervalo = findViewById(R.id.bloco_intervalo);

        criarBotoesDeDias();
        for (String texto : INSTRUCOES) {
            Chip c = novoChipEscolha(texto);
            c.setTag(texto);
            grupoInstrucao.addView(c);
        }
        for (int minutos : INTERVALOS) {
            Chip c = novoChipEscolha(minutos + " min");
            c.setTag(minutos);
            grupoIntervalo.addView(c);
        }

        swInsistir.setOnCheckedChangeListener((b, marcado) ->
                blocoIntervalo.setVisibility(marcado ? View.VISIBLE : View.GONE));

        long id = getIntent().getLongExtra(EXTRA_ID, -1);
        if (id != -1) {
            editando = dao.buscar(id);
        }
        if (editando != null) {
            toolbar.setTitle("Editar remédio");
            etNome.setText(editando.nome);
            etDose.setText(editando.dose);
            etQuantidade.setText(editando.quantidade);
            for (String h : editando.horarios.split(",")) {
                if (!h.trim().isEmpty()) horarios.add(h.trim());
            }
            for (int i = 0; i < 7; i++) {
                dias[i] = editando.dias.length() > i && editando.dias.charAt(i) == '1';
            }
            marcarPorTag(grupoInstrucao, editando.instrucao);
            swInsistir.setChecked(editando.insistir);
            marcarPorTag(grupoIntervalo, editando.intervaloMin);
            findViewById(R.id.btn_excluir).setVisibility(View.VISIBLE);
        } else {
            toolbar.setTitle("Novo remédio");
            horarios.add("08:00");
            marcarPorTag(grupoInstrucao, "Após a refeição");
            swInsistir.setChecked(true);
            marcarPorTag(grupoIntervalo, 10);
        }
        if (grupoIntervalo.getCheckedChipId() == View.NO_ID) {
            marcarPorTag(grupoIntervalo, 10);
        }
        blocoIntervalo.setVisibility(swInsistir.isChecked() ? View.VISIBLE : View.GONE);
        atualizarBotoesDeDias();
        reconstruirHorarios();

        findViewById(R.id.btn_salvar).setOnClickListener(v -> salvar());
        findViewById(R.id.btn_excluir).setOnClickListener(v -> confirmarExclusao());
    }

    private Chip novoChipEscolha(String texto) {
        return Estilo.chip(this, texto, getColor(R.color.roxo_principal));
    }

    private void marcarPorTag(ChipGroup grupo, Object tag) {
        for (int i = 0; i < grupo.getChildCount(); i++) {
            Chip c = (Chip) grupo.getChildAt(i);
            if (c.getTag() != null && c.getTag().equals(tag)) {
                c.setChecked(true);
                return;
            }
        }
    }

    private Object tagMarcada(ChipGroup grupo) {
        Chip c = grupo.findViewById(grupo.getCheckedChipId());
        return c != null ? c.getTag() : null;
    }

    private void reconstruirHorarios() {
        Collections.sort(horarios);
        chipsHorarios.removeAllViews();
        for (String h : new ArrayList<>(horarios)) {
            Chip c = chipDeHorario(h, R.drawable.ic_relogio);
            // Tocar no horário pergunta se quer remover.
            c.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                    .setTitle("Remover o horário " + h + "?")
                    .setNegativeButton("Cancelar", null)
                    .setPositiveButton("Remover", (d, w) -> {
                        horarios.remove(h);
                        reconstruirHorarios();
                    })
                    .show());
            chipsHorarios.addView(c);
        }
        Chip mais = chipDeHorario("Horário", R.drawable.ic_mais_roxo);
        mais.setTextColor(getColor(R.color.roxo_principal));
        mais.setOnClickListener(v -> escolherHorario());
        chipsHorarios.addView(mais);
    }

    private Chip chipDeHorario(String texto, int icone) {
        float d = getResources().getDisplayMetrics().density;
        Chip c = Estilo.chip(this, texto, getColor(R.color.branco));
        c.setCheckable(false);
        c.setTextColor(getColor(R.color.texto));
        c.setChipStrokeColor(ColorStateList.valueOf(getColor(R.color.roxo_borda)));
        c.setChipIconResource(icone);
        c.setChipIconSize(16 * d);
        c.setChipIconVisible(true);
        c.setChipStartPadding(10 * d);
        return c;
    }

    private void escolherHorario() {
        new TimePickerDialog(this, (view, h, m) -> {
            String hora = Datas.hora(h, m);
            if (!horarios.contains(hora)) {
                horarios.add(hora);
                reconstruirHorarios();
            }
        }, 8, 0, true).show();
    }

    private void criarBotoesDeDias() {
        LinearLayout linha = findViewById(R.id.dias_semana);
        float d = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 7; i++) {
            final int indice = i;
            TextView t = new TextView(this);
            t.setLayoutParams(new LinearLayout.LayoutParams((int) (40 * d), (int) (40 * d)));
            t.setGravity(Gravity.CENTER);
            t.setText(String.valueOf(LETRAS_DIAS.charAt(i)));
            t.setTextSize(14);
            t.setOnClickListener(v -> {
                dias[indice] = !dias[indice];
                atualizarBotoesDeDias();
            });
            botoesDias[i] = t;
            linha.addView(t);
            if (i < 6) {
                View espaco = new View(this);
                espaco.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
                linha.addView(espaco);
            }
        }
    }

    private void atualizarBotoesDeDias() {
        int todos = 0;
        for (int i = 0; i < 7; i++) {
            TextView t = botoesDias[i];
            if (dias[i]) {
                todos++;
                t.setBackgroundResource(R.drawable.bg_dia_selecionado);
                t.setTextColor(getColor(R.color.branco));
            } else {
                t.setBackgroundResource(R.drawable.bg_dia_vazio);
                t.setTextColor(getColor(R.color.texto));
            }
        }
        ((TextView) findViewById(R.id.tv_resumo_dias))
                .setText(todos == 7 ? "Todos os dias" : todos + " dias por semana");
    }

    private void salvar() {
        String nome = etNome.getText() == null ? "" : etNome.getText().toString().trim();
        if (nome.isEmpty()) {
            etNome.setError("Escreva o nome do remédio");
            etNome.requestFocus();
            return;
        }
        if (horarios.isEmpty()) {
            Toast.makeText(this, "Adicione pelo menos um horário", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sbDias = new StringBuilder();
        boolean algumDia = false;
        for (boolean b : dias) {
            sbDias.append(b ? '1' : '0');
            algumDia |= b;
        }
        if (!algumDia) {
            Toast.makeText(this, "Escolha pelo menos um dia da semana", Toast.LENGTH_SHORT).show();
            return;
        }

        // Cancela os alarmes antigos antes de mudar os horários.
        java.util.Set<String> anteriores = new java.util.HashSet<>();
        if (editando != null) {
            anteriores = Agendador.horasDe(editando);
            Agendador.cancelarRemedio(this, editando);
        }

        Remedio r = editando != null ? editando : new Remedio();
        r.nome = nome;
        r.dose = textoDe(etDose);
        r.quantidade = textoDe(etQuantidade);
        Object instrucao = tagMarcada(grupoInstrucao);
        r.instrucao = instrucao != null ? (String) instrucao : "";
        Collections.sort(horarios);
        r.horarios = android.text.TextUtils.join(",", horarios);
        r.dias = sbDias.toString();
        r.insistir = swInsistir.isChecked();
        Object intervalo = tagMarcada(grupoIntervalo);
        r.intervaloMin = intervalo != null ? (Integer) intervalo : 10;

        if (editando != null) {
            dao.atualizar(r);
        } else {
            r.id = dao.inserir(r);
        }
        Agendador.agendarRemedio(this, r, anteriores);
        finish();
    }

    private String textoDe(EditText campo) {
        return campo.getText() == null ? "" : campo.getText().toString().trim();
    }

    private void confirmarExclusao() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Excluir remédio?")
                .setMessage("Ele some da lista e o histórico de “já tomei” também é apagado.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Excluir", (d, w) -> {
                    Agendador.cancelarRemedio(this, editando);
                    dao.excluirTomadasDoRemedio(editando.id);
                    dao.excluir(editando);
                    finish();
                })
                .show();
    }
}
