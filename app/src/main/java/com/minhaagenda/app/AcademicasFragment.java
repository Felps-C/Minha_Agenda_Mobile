package com.minhaagenda.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Calendário de entregas e lista de atividades. */
public class AcademicasFragment extends Fragment {

    private Calendar mes;
    private String selecionada; // null = mostra a lista geral
    private boolean concluidas;

    private TextView tvMes, tvRotulo, tvContagem, tvVazio;
    private ChipGroup filtros;
    private Chip chipPendentes, chipConcluidas;
    private DiaAdapter diaAdapter;
    private AtividadeAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_academicas, container, false);
        Context ctx = requireContext();
        mes = Calendar.getInstance();
        mes.set(Calendar.DAY_OF_MONTH, 1);

        tvMes = v.findViewById(R.id.tv_mes);
        tvRotulo = v.findViewById(R.id.tv_dia_titulo);
        tvContagem = v.findViewById(R.id.tv_contagem);
        tvVazio = v.findViewById(R.id.tv_vazio);

        RecyclerView grade = v.findViewById(R.id.grade_dias);
        grade.setLayoutManager(new GridLayoutManager(ctx, 7));
        grade.setNestedScrollingEnabled(false);
        diaAdapter = new DiaAdapter(dia -> {
            // Tocar de novo no dia escolhido volta para a lista geral.
            selecionada = dia.iso.equals(selecionada) ? null : dia.iso;
            if (!dia.doMes) {
                mes = Datas.deIso(dia.iso);
                mes.set(Calendar.DAY_OF_MONTH, 1);
            }
            recarregar();
        });
        grade.setAdapter(diaAdapter);

        RecyclerView lista = v.findViewById(R.id.lista_atividades);
        lista.setLayoutManager(new LinearLayoutManager(ctx));
        lista.setNestedScrollingEnabled(false);
        adapter = new AtividadeAdapter(a -> startActivity(
                new Intent(requireContext(), DetalheAtividadeActivity.class)
                        .putExtra(DetalheAtividadeActivity.EXTRA_ID, a.id)));
        lista.setAdapter(adapter);

        filtros = v.findViewById(R.id.filtros);
        chipPendentes = Estilo.chip(ctx, "Pendentes", ctx.getColor(R.color.roxo_principal));
        chipConcluidas = Estilo.chip(ctx, "Concluídas", ctx.getColor(R.color.roxo_principal));
        filtros.addView(chipPendentes);
        filtros.addView(chipConcluidas);
        (concluidas ? chipConcluidas : chipPendentes).setChecked(true);
        chipPendentes.setOnClickListener(b -> filtrar(false));
        chipConcluidas.setOnClickListener(b -> filtrar(true));

        v.findViewById(R.id.btn_anterior).setOnClickListener(b -> mudarMes(-1));
        v.findViewById(R.id.btn_proximo).setOnClickListener(b -> mudarMes(1));
        v.findViewById(R.id.fab_nova).setOnClickListener(b -> {
            Intent i = new Intent(requireContext(), NovaAtividadeActivity.class);
            if (selecionada != null) i.putExtra(NovaAtividadeActivity.EXTRA_DATA, selecionada);
            startActivity(i);
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    private void filtrar(boolean mostrarConcluidas) {
        concluidas = mostrarConcluidas;
        recarregar();
    }

    private void mudarMes(int passo) {
        mes.add(Calendar.MONTH, passo);
        selecionada = null;
        recarregar();
    }

    private void recarregar() {
        Context ctx = requireContext();
        List<Atividade> todas = AppDatabase.get(ctx).atividadeDao().todas();

        Set<String> comEntrega = new HashSet<>();
        int pendentes = 0;
        for (Atividade a : todas) {
            if (!a.concluida) {
                pendentes++;
                comEntrega.add(a.data);
            }
        }

        Calendar c = (Calendar) mes.clone();
        int antes = c.get(Calendar.DAY_OF_WEEK) - 1;
        int celulas = (antes + mes.getActualMaximum(Calendar.DAY_OF_MONTH) + 6) / 7 * 7;
        c.add(Calendar.DAY_OF_MONTH, -antes);
        String hoje = Datas.iso(Calendar.getInstance());
        List<DiaAdapter.Dia> dias = new ArrayList<>();
        for (int i = 0; i < celulas; i++) {
            DiaAdapter.Dia d = new DiaAdapter.Dia();
            d.iso = Datas.iso(c);
            d.numero = c.get(Calendar.DAY_OF_MONTH);
            d.doMes = c.get(Calendar.MONTH) == mes.get(Calendar.MONTH);
            d.hoje = d.iso.equals(hoje);
            d.selecionado = d.iso.equals(selecionada);
            if (comEntrega.contains(d.iso)) {
                d.cores = Collections.singletonList(ctx.getColor(R.color.tipo_academico));
            }
            dias.add(d);
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        diaAdapter.definir(dias);
        tvMes.setText(Datas.tituloMes(mes));
        chipPendentes.setText("Pendentes · " + pendentes);

        List<Atividade> mostrar = new ArrayList<>();
        for (Atividade a : todas) {
            if (selecionada != null ? a.data.equals(selecionada) : a.concluida == concluidas) {
                mostrar.add(a);
            }
        }
        if (selecionada == null && concluidas) Collections.reverse(mostrar);
        adapter.definir(mostrar);

        filtros.setVisibility(selecionada == null ? View.VISIBLE : View.GONE);
        if (selecionada != null) {
            tvRotulo.setText(Datas.tituloDia(Datas.deIso(selecionada)));
            tvContagem.setText(mostrar.size() == 1 ? "1 atividade" : mostrar.size() + " atividades");
        } else {
            tvRotulo.setText(concluidas ? "CONCLUÍDAS" : "PRÓXIMAS ENTREGAS");
            tvContagem.setText("");
        }
        tvVazio.setVisibility(mostrar.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
