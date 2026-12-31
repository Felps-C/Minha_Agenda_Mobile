package com.minhaagenda.app;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Mostra os quadradinhos (5 ou 6 semanas) do calendário. */
public class DiaAdapter extends RecyclerView.Adapter<DiaAdapter.VH> {

    public static class Dia {
        public String iso;
        public int numero;
        public boolean doMes;
        public boolean hoje;
        public boolean selecionado;
        public List<Integer> cores = new ArrayList<>();
    }

    public interface Listener {
        void aoClicar(Dia dia);
    }

    private List<Dia> itens = new ArrayList<>();
    private final Listener listener;

    public DiaAdapter(Listener listener) {
        this.listener = listener;
    }

    public void definir(List<Dia> novos) {
        itens = novos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dia, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Dia d = itens.get(position);
        android.content.Context ctx = h.itemView.getContext();

        h.numero.setText(String.valueOf(d.numero));

        if (d.selecionado) {
            h.numero.setBackgroundResource(R.drawable.bg_dia_selecionado);
            h.numero.setTextColor(ctx.getColor(R.color.branco));
            h.numero.setTypeface(ResourcesCompat.getFont(ctx, R.font.inter_bold));
        } else if (d.hoje) {
            h.numero.setBackgroundResource(R.drawable.bg_dia_hoje);
            h.numero.setTextColor(ctx.getColor(R.color.roxo_principal));
            h.numero.setTypeface(ResourcesCompat.getFont(ctx, R.font.inter_bold));
        } else {
            h.numero.setBackground(null);
            h.numero.setTextColor(ctx.getColor(d.doMes ? R.color.texto : R.color.texto_apagado));
            h.numero.setTypeface(ResourcesCompat.getFont(ctx, R.font.inter_regular));
        }

        h.pontos.removeAllViews();
        int tam = (int) (6 * ctx.getResources().getDisplayMetrics().density);
        int margem = (int) (1.5f * ctx.getResources().getDisplayMetrics().density);
        for (int cor : d.cores) {
            View ponto = new View(ctx);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(tam, tam);
            lp.setMargins(margem, 0, margem, 0);
            ponto.setLayoutParams(lp);
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(cor);
            ponto.setBackground(g);
            h.pontos.addView(ponto);
        }

        h.itemView.setOnClickListener(v -> listener.aoClicar(d));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView numero;
        final LinearLayout pontos;

        VH(@NonNull View v) {
            super(v);
            numero = v.findViewById(R.id.tv_numero);
            pontos = v.findViewById(R.id.pontos);
        }
    }
}
