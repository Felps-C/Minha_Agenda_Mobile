package com.minhaagenda.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Tela inicial: calendário do mês, bolinhas por tipo e anotações do dia escolhido. */
public class HomeFragment extends Fragment {

    private Calendar mes;          // sempre no dia 1 do mês mostrado
    private String selecionada;    // dia escolhido (aaaa-mm-dd)

    private TextView tvMes;
    private TextView tvDiaTitulo;
    private TextView tvContagem;
    private TextView tvVazio;
    private DiaAdapter diaAdapter;
    private AnotacaoAdapter anotacaoAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);

        mes = Calendar.getInstance();
        mes.set(Calendar.DAY_OF_MONTH, 1);
        selecionada = Datas.iso(Calendar.getInstance());

        tvMes = v.findViewById(R.id.tv_mes);
        tvDiaTitulo = v.findViewById(R.id.tv_dia_titulo);
        tvContagem = v.findViewById(R.id.tv_contagem);
        tvVazio = v.findViewById(R.id.tv_vazio);

        RecyclerView grade = v.findViewById(R.id.grade_dias);
        grade.setLayoutManager(new GridLayoutManager(requireContext(), 7));
        grade.setNestedScrollingEnabled(false);
        diaAdapter = new DiaAdapter(dia -> {
            selecionada = dia.iso;
            if (!dia.doMes) {
                mes = Datas.deIso(dia.iso);
                mes.set(Calendar.DAY_OF_MONTH, 1);
            }
            recarregar();
        });
        grade.setAdapter(diaAdapter);

        RecyclerView lista = v.findViewById(R.id.lista_anotacoes);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        lista.setNestedScrollingEnabled(false);
        anotacaoAdapter = new AnotacaoAdapter(a -> {
            if (a.id < 0) {
                startActivity(new Intent(requireContext(), DetalheAtividadeActivity.class)
                        .putExtra(DetalheAtividadeActivity.EXTRA_ID, -a.id));
                return;
            }
            if (Tipo.de(a.tipo) == Tipo.ENTRETENIMENTO) {
                startActivity(new Intent(requireContext(), DetalheEntretenimentoActivity.class)
                        .putExtra(DetalheEntretenimentoActivity.EXTRA_ID, a.id));
                return;
            }
            Intent i = new Intent(requireContext(), NovaAnotacaoActivity.class);
            i.putExtra(NovaAnotacaoActivity.EXTRA_ID, a.id);
            startActivity(i);
        });
        lista.setAdapter(anotacaoAdapter);

        v.findViewById(R.id.btn_anterior).setOnClickListener(b -> {
            mes.add(Calendar.MONTH, -1);
            recarregar();
        });
        v.findViewById(R.id.btn_proximo).setOnClickListener(b -> {
            mes.add(Calendar.MONTH, 1);
            recarregar();
        });

        ExtendedFloatingActionButton fab = v.findViewById(R.id.fab_nova);
        fab.setOnClickListener(b -> {
            Intent i = new Intent(requireContext(), NovaAnotacaoActivity.class);
            i.putExtra(NovaAnotacaoActivity.EXTRA_DATA, selecionada);
            startActivity(i);
        });

        montarLegenda((LinearLayout) v.findViewById(R.id.legenda));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    private void recarregar() {
        Context ctx = requireContext();
        AnotacaoDao dao = AppDatabase.get(ctx).anotacaoDao();

        // Primeiro quadradinho = domingo da semana do dia 1
        Calendar c = (Calendar) mes.clone();
        c.add(Calendar.DAY_OF_MONTH, -(c.get(Calendar.DAY_OF_WEEK) - 1));
        String inicio = Datas.iso(c);
        Calendar ultimo = (Calendar) c.clone();
        // 5 ou 6 semanas, conforme o mês (como no protótipo)
        int antes = mes.get(Calendar.DAY_OF_WEEK) - 1;
        int celulas = (antes + mes.getActualMaximum(Calendar.DAY_OF_MONTH) + 6) / 7 * 7;
        ultimo.add(Calendar.DAY_OF_MONTH, celulas - 1);
        String fim = Datas.iso(ultimo);

        // Cores (bolinhas) de cada dia
        Map<String, List<Integer>> coresPorDia = new HashMap<>();
        for (Anotacao a : dao.doPeriodo(inicio, fim)) {
            List<Integer> lista = coresPorDia.get(a.data);
            if (lista == null) {
                lista = new ArrayList<>();
                coresPorDia.put(a.data, lista);
            }
            int cor = ctx.getColor(Tipo.de(a.tipo).cor);
            if (!lista.contains(cor) && lista.size() < 4) {
                lista.add(cor);
            }
        }

        AtividadeDao atividades = AppDatabase.get(ctx).atividadeDao();
        int laranja = ctx.getColor(R.color.tipo_academico);
        for (Atividade a : atividades.doPeriodo(inicio, fim)) {
            List<Integer> lista = coresPorDia.get(a.data);
            if (lista == null) {
                lista = new ArrayList<>();
                coresPorDia.put(a.data, lista);
            }
            if (!lista.contains(laranja) && lista.size() < 4) lista.add(laranja);
        }

        String hoje = Datas.iso(Calendar.getInstance());
        int mesMostrado = mes.get(Calendar.MONTH);
        List<DiaAdapter.Dia> dias = new ArrayList<>();
        for (int i = 0; i < celulas; i++) {
            DiaAdapter.Dia d = new DiaAdapter.Dia();
            d.iso = Datas.iso(c);
            d.numero = c.get(Calendar.DAY_OF_MONTH);
            d.doMes = c.get(Calendar.MONTH) == mesMostrado;
            d.hoje = d.iso.equals(hoje);
            d.selecionado = d.iso.equals(selecionada);
            List<Integer> cores = coresPorDia.get(d.iso);
            if (cores != null) {
                d.cores = cores;
            }
            dias.add(d);
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        diaAdapter.definir(dias);
        tvMes.setText(Datas.tituloMes(mes));

        // Anotações do dia escolhido
        List<Anotacao> doDia = new ArrayList<>(dao.doDia(selecionada));
        // Entregas do dia aparecem como itens (id negativo, não vão para o banco).
        for (Atividade a : atividades.doPeriodo(selecionada, selecionada)) {
            Anotacao item = new Anotacao();
            item.id = -a.id;
            item.titulo = a.titulo;
            item.tipo = Tipo.ACADEMICO.name();
            item.data = a.data;
            item.hora = a.hora;
            doDia.add(item);
        }
        Collections.sort(doDia, (x, y) -> x.hora.compareTo(y.hora));
        tvDiaTitulo.setText(Datas.tituloDia(Datas.deIso(selecionada)));
        tvContagem.setText(doDia.size() == 1 ? "1 anotação" : doDia.size() + " anotações");
        anotacaoAdapter.definir(doDia);
        tvVazio.setVisibility(doDia.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** Volta para o mês e o dia de hoje (botão da barra superior). */
    public void irParaHoje() {
        mes = Calendar.getInstance();
        mes.set(Calendar.DAY_OF_MONTH, 1);
        selecionada = Datas.iso(Calendar.getInstance());
        recarregar();
    }

    /** Legenda: bolinha + nome de cada tipo, com 4 na primeira linha. */
    private void montarLegenda(LinearLayout legenda) {
        Context ctx = requireContext();
        float d = ctx.getResources().getDisplayMetrics().density;
        LinearLayout linha = null;
        int i = 0;
        for (Tipo t : Tipo.values()) {
            if (i++ % 4 == 0) {
                linha = new LinearLayout(ctx);
                linha.setPadding(0, 0, 0, (int) (4 * d));
                legenda.addView(linha);
            }
            LinearLayout item = new LinearLayout(ctx);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(0, 0, (int) (8 * d), 0);

            View ponto = new View(ctx);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams((int) (8 * d), (int) (8 * d));
            lp.setMarginEnd((int) (4 * d));
            ponto.setLayoutParams(lp);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(ctx.getColor(t.cor));
            ponto.setBackground(g);

            TextView nome = new TextView(ctx);
            nome.setText(t.rotulo);
            nome.setTextSize(10);
            nome.setTypeface(ResourcesCompat.getFont(ctx, R.font.inter_medium));
            nome.setTextColor(ctx.getColor(R.color.texto_legenda));

            item.addView(ponto);
            item.addView(nome);
            linha.addView(item);
        }
    }
}
