package com.minhaagenda.app;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Calendar;

/** Lista de filmes, séries, jogos e livros. */
public class EntretenimentoFragment extends Fragment {

    private Categoria filtro; // null = todos

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_entretenimento, container, false);
        ChipGroup filtros = v.findViewById(R.id.filtros);
        adicionarFiltro(filtros, "Todos", null);
        for (Categoria c : Categoria.values()) adicionarFiltro(filtros, c.plural, c);

        v.findViewById(R.id.fab_nova).setOnClickListener(b -> startActivity(
                new Intent(requireContext(), NovaAnotacaoActivity.class)
                        .putExtra(NovaAnotacaoActivity.EXTRA_TIPO, Tipo.ENTRETENIMENTO.name())
                        .putExtra(NovaAnotacaoActivity.EXTRA_CATEGORIA,
                                filtro != null ? filtro.name() : null)));
        return v;
    }

    private void adicionarFiltro(ChipGroup grupo, String texto, Categoria categoria) {
        Context ctx = requireContext();
        Chip chip = Estilo.chip(ctx, texto, ctx.getColor(R.color.roxo_principal));
        grupo.addView(chip);
        chip.setChecked(categoria == filtro);
        chip.setOnClickListener(v -> {
            filtro = categoria;
            recarregar(requireView());
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        recarregar(requireView());
    }

    private void recarregar(View v) {
        LinearLayout proximos = v.findViewById(R.id.lista_proximos);
        LinearLayout semData = v.findViewById(R.id.lista_sem_data);
        LinearLayout anteriores = v.findViewById(R.id.lista_anteriores);
        proximos.removeAllViews();
        semData.removeAllViews();
        anteriores.removeAllViews();

        String hoje = Datas.iso(Calendar.getInstance());
        AnotacaoDao dao = AppDatabase.get(requireContext()).anotacaoDao();
        for (Anotacao a : dao.entretenimento()) {
            if (filtro != null && !filtro.name().equals(a.categoria)) continue;
            LinearLayout destino = a.data.isEmpty() ? semData
                    : (a.concluida && a.data.compareTo(hoje) < 0 ? anteriores : proximos);
            destino.addView(criarItem(destino, a));
        }

        mostrarSecao(v, R.id.rotulo_proximos, proximos);
        mostrarSecao(v, R.id.rotulo_sem_data, semData);
        mostrarSecao(v, R.id.rotulo_anteriores, anteriores);
        boolean vazio = proximos.getChildCount() + semData.getChildCount()
                + anteriores.getChildCount() == 0;
        v.findViewById(R.id.tv_vazio).setVisibility(vazio ? View.VISIBLE : View.GONE);
    }

    private void mostrarSecao(View v, int rotulo, LinearLayout lista) {
        v.findViewById(rotulo).setVisibility(lista.getChildCount() > 0 ? View.VISIBLE : View.GONE);
    }

    private View criarItem(ViewGroup pai, Anotacao a) {
        View item = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_entretenimento, pai, false);
        ((ImageView) item.findViewById(R.id.img_categoria))
                .setImageResource(Categoria.iconeDe(a.categoria));
        TextView titulo = item.findViewById(R.id.tv_titulo);
        titulo.setText(a.titulo);
        if (a.concluida) {
            // Concluído: título riscado e apagado
            titulo.setPaintFlags(titulo.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            titulo.setTextColor(requireContext().getColor(R.color.texto_apagado));
        }
        String situacao = a.concluida ? "Concluído"
                : a.data.isEmpty() ? "Lista de desejos" : Categoria.quando(a);
        ((TextView) item.findViewById(R.id.tv_detalhe))
                .setText(Categoria.rotuloDe(a.categoria) + " · " + situacao);

        ImageView check = item.findViewById(R.id.img_check);
        check.setBackgroundResource(a.concluida
                ? R.drawable.bg_entret_feito : R.drawable.bg_check_vazio);
        check.setImageResource(a.concluida ? R.drawable.ic_salvar : 0);
        check.setContentDescription(a.concluida ? "Desmarcar" : "Marcar como concluído");
        check.setOnClickListener(x -> {
            DetalheEntretenimentoActivity.alternarConcluido(requireContext(), a);
            recarregar(requireView());
        });

        item.setOnClickListener(x -> startActivity(
                new Intent(requireContext(), DetalheEntretenimentoActivity.class)
                        .putExtra(DetalheEntretenimentoActivity.EXTRA_ID, a.id)));
        return item;
    }
}
