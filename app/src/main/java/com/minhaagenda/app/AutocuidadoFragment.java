package com.minhaagenda.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Aba Autocuidado: remédios do dia, por período, com o "já tomei". */
public class AutocuidadoFragment extends Fragment {

    private View cardResumo;
    private TextView tvData;
    private TextView tvContagem;
    private TextView tvProximo;
    private TextView tvVazio;
    private LinearProgressIndicator progresso;
    private RemedioAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_autocuidado, container, false);

        cardResumo = v.findViewById(R.id.card_resumo);
        tvData = v.findViewById(R.id.tv_data);
        tvContagem = v.findViewById(R.id.tv_contagem);
        tvProximo = v.findViewById(R.id.tv_proximo);
        tvVazio = v.findViewById(R.id.tv_vazio);
        progresso = v.findViewById(R.id.progresso);

        RecyclerView lista = v.findViewById(R.id.lista_remedios);
        lista.setLayoutManager(new LinearLayoutManager(requireContext()));
        lista.setNestedScrollingEnabled(false);
        adapter = new RemedioAdapter(new RemedioAdapter.Listener() {
            @Override
            public void aoAlternarTomado(RemedioAdapter.Linha linha) {
                alternarTomado(linha);
            }

            @Override
            public void aoAbrir(RemedioAdapter.Linha linha) {
                Intent i = new Intent(requireContext(), NovoRemedioActivity.class);
                i.putExtra(NovoRemedioActivity.EXTRA_ID, linha.remedio.id);
                startActivity(i);
            }
        });
        lista.setAdapter(adapter);

        ExtendedFloatingActionButton fab = v.findViewById(R.id.fab_novo);
        fab.setOnClickListener(b ->
                startActivity(new Intent(requireContext(), NovoRemedioActivity.class)));
        // "Já tomei" tocado na barra de notificações: atualiza ao voltar o foco.
        v.getViewTreeObserver().addOnWindowFocusChangeListener(focado -> {
            if (focado && isResumed()) recarregar();
        });
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar();
    }

    private void alternarTomado(RemedioAdapter.Linha linha) {
        RemedioDao dao = AppDatabase.get(requireContext()).remedioDao();
        String hoje = Datas.iso(Calendar.getInstance());
        if (linha.tomado) {
            dao.excluirTomada(linha.remedio.id, hoje, linha.hora);
            // Desmarcou uma dose que já passou: volta a insistir.
            if (linha.remedio.insistir
                    && Horarios.momento(hoje, linha.hora) <= System.currentTimeMillis()) {
                Agendador.agendarRepeticao(requireContext(), linha.remedio.id, hoje, linha.hora,
                        System.currentTimeMillis() + Math.max(linha.remedio.intervaloMin, 1) * 60_000L);
            }
        } else if (dao.contarTomada(linha.remedio.id, hoje, linha.hora) == 0) {
            Tomada t = new Tomada();
            t.remedioId = linha.remedio.id;
            t.data = hoje;
            t.hora = linha.hora;
            t.tomadoEm = System.currentTimeMillis();
            dao.inserirTomada(t);
            Agendador.cancelarRepeticao(requireContext(), linha.remedio.id, linha.hora);
            Notificacoes.fechar(requireContext(), Agendador.chave(linha.remedio.id, linha.hora));
        }
        recarregar();
    }

    private void recarregar() {
        RemedioDao dao = AppDatabase.get(requireContext()).remedioDao();
        Calendar agora = Calendar.getInstance();
        String hoje = Datas.iso(agora);
        int diaSemana = agora.get(Calendar.DAY_OF_WEEK) - 1; // domingo = 0
        String horaAgora = Datas.hora(agora.get(Calendar.HOUR_OF_DAY), agora.get(Calendar.MINUTE));

        Set<String> tomadas = new HashSet<>();
        for (Tomada t : dao.tomadasDoDia(hoje)) {
            tomadas.add(t.remedioId + "|" + t.hora);
        }

        // Um "horário" para cada remédio que se toma hoje
        List<RemedioAdapter.Linha> horarios = new ArrayList<>();
        for (Remedio r : dao.todos()) {
            if (r.dias == null || r.dias.length() <= diaSemana || r.dias.charAt(diaSemana) != '1') {
                continue;
            }
            for (String hora : r.horarios.split(",")) {
                hora = hora.trim();
                if (hora.isEmpty()) continue;
                RemedioAdapter.Linha l = new RemedioAdapter.Linha();
                l.remedio = r;
                l.hora = hora;
                l.tomado = tomadas.contains(r.id + "|" + hora);
                horarios.add(l);
            }
        }
        Collections.sort(horarios, (a, b) -> {
            int c = a.hora.compareTo(b.hora);
            return c != 0 ? c : a.remedio.nome.compareToIgnoreCase(b.remedio.nome);
        });

        // Resumo
        int total = horarios.size();
        int feitos = 0;
        RemedioAdapter.Linha proximo = null;
        RemedioAdapter.Linha atrasado = null;
        for (RemedioAdapter.Linha l : horarios) {
            if (l.tomado) {
                feitos++;
            } else if (l.hora.compareTo(horaAgora) >= 0) {
                if (proximo == null) proximo = l;
            } else if (atrasado == null) {
                atrasado = l;
            }
        }

        cardResumo.setVisibility(total == 0 ? View.GONE : View.VISIBLE);
        tvVazio.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
        tvData.setText(Datas.tituloDia(agora));
        tvContagem.setText(feitos + " de " + total);
        progresso.setMax(Math.max(total, 1));
        progresso.setProgressCompat(feitos, true);
        if (feitos == total && total > 0) {
            tvProximo.setText("Tudo certo por hoje!");
        } else if (atrasado != null) {
            tvProximo.setText("Atrasado: " + atrasado.remedio.nome + " às " + atrasado.hora);
        } else if (proximo != null) {
            tvProximo.setText("Próximo: " + proximo.remedio.nome + " às " + proximo.hora);
        } else {
            tvProximo.setText("");
        }

        // Lista com títulos de período
        List<RemedioAdapter.Linha> linhas = new ArrayList<>();
        adicionarPeriodo(linhas, "MANHÃ", horarios, "00:00", "12:00");
        adicionarPeriodo(linhas, "TARDE", horarios, "12:00", "18:00");
        adicionarPeriodo(linhas, "NOITE", horarios, "18:00", "99:99");
        adapter.definir(linhas);
    }

    /** Adiciona o título e os remédios cujo horário está em [de, ate). */
    private void adicionarPeriodo(List<RemedioAdapter.Linha> destino, String titulo,
                                  List<RemedioAdapter.Linha> todos, String de, String ate) {
        List<RemedioAdapter.Linha> doPeriodo = new ArrayList<>();
        for (RemedioAdapter.Linha l : todos) {
            if (l.hora.compareTo(de) >= 0 && l.hora.compareTo(ate) < 0) {
                doPeriodo.add(l);
            }
        }
        if (doPeriodo.isEmpty()) return;
        RemedioAdapter.Linha cab = new RemedioAdapter.Linha();
        cab.cabecalho = true;
        cab.titulo = titulo;
        destino.add(cab);
        destino.addAll(doPeriodo);
    }
}
