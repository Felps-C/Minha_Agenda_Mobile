package com.minhaagenda.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Lista do dia: títulos de período (MANHÃ, TARDE, NOITE) e um cartão por horário de remédio. */
public class RemedioAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public static class Linha {
        public boolean cabecalho;
        public String titulo;        // quando é cabeçalho
        public Remedio remedio;      // quando é remédio
        public String hora;
        public boolean tomado;
    }

    public interface Listener {
        void aoAlternarTomado(Linha linha);

        void aoAbrir(Linha linha);
    }

    private static final int TIPO_CABECALHO = 0;
    private static final int TIPO_REMEDIO = 1;

    private List<Linha> itens = new ArrayList<>();
    private final Listener listener;

    public RemedioAdapter(Listener listener) {
        this.listener = listener;
    }

    public void definir(List<Linha> novos) {
        itens = novos;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return itens.get(position).cabecalho ? TIPO_CABECALHO : TIPO_REMEDIO;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TIPO_CABECALHO) {
            return new CabecalhoVH(inf.inflate(R.layout.item_periodo, parent, false));
        }
        return new RemedioVH(inf.inflate(R.layout.item_remedio, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Linha l = itens.get(position);
        if (holder instanceof CabecalhoVH) {
            ((CabecalhoVH) holder).titulo.setText(l.titulo);
            return;
        }
        RemedioVH h = (RemedioVH) holder;
        Remedio r = l.remedio;

        String nome = r.nome;
        if (r.dose != null && !r.dose.isEmpty()) {
            nome += " · " + r.dose;
        }
        h.nome.setText(nome);

        StringBuilder detalhe = new StringBuilder(l.hora);
        if (r.quantidade != null && !r.quantidade.isEmpty()) {
            detalhe.append(" · ").append(r.quantidade);
        }
        if (r.instrucao != null && !r.instrucao.isEmpty()) {
            detalhe.append(" · ").append(r.instrucao.toLowerCase());
        }
        h.detalhe.setText(detalhe.toString());
        h.nome.setAlpha(l.tomado ? 0.6f : 1f);

        if (l.tomado) {
            h.check.setBackgroundResource(R.drawable.bg_check_cheio);
            h.check.setImageResource(R.drawable.ic_check_branco);
            h.check.setContentDescription("Tomado. Toque para desmarcar");
        } else {
            h.check.setBackgroundResource(R.drawable.bg_check_vazio);
            h.check.setImageDrawable(null);
            h.check.setContentDescription("Marcar como tomado");
        }

        h.check.setOnClickListener(v -> listener.aoAlternarTomado(l));
        h.itemView.setOnClickListener(v -> listener.aoAbrir(l));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class CabecalhoVH extends RecyclerView.ViewHolder {
        final TextView titulo;

        CabecalhoVH(@NonNull View v) {
            super(v);
            titulo = v.findViewById(R.id.tv_periodo);
        }
    }

    static class RemedioVH extends RecyclerView.ViewHolder {
        final TextView nome;
        final TextView detalhe;
        final ImageView check;

        RemedioVH(@NonNull View v) {
            super(v);
            nome = v.findViewById(R.id.tv_nome);
            detalhe = v.findViewById(R.id.tv_detalhe);
            check = v.findViewById(R.id.check);
        }
    }
}
