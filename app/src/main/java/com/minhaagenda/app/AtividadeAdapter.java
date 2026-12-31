package com.minhaagenda.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AtividadeAdapter extends RecyclerView.Adapter<AtividadeAdapter.VH> {

    public interface Listener {
        void aoClicar(Atividade a);
    }

    private List<Atividade> itens = new ArrayList<>();
    private final Listener listener;

    public AtividadeAdapter(Listener listener) {
        this.listener = listener;
    }

    public void definir(List<Atividade> novas) {
        itens = novas;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_atividade, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Atividade a = itens.get(position);
        h.disciplina.setText(a.disciplina);
        h.titulo.setText(a.titulo);
        h.entrega.setText(Academico.entregaCurta(a));
        Academico.selo(h.selo, a);
        Academico.progresso(h.barra, h.contagem, AppDatabase.get(h.itemView.getContext())
                .atividadeDao().partes(a.id));
        h.itemView.setOnClickListener(v -> listener.aoClicar(a));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView disciplina, selo, titulo, entrega, contagem;
        final ProgressBar barra;

        VH(@NonNull View v) {
            super(v);
            disciplina = v.findViewById(R.id.tv_disciplina);
            selo = v.findViewById(R.id.tv_selo);
            titulo = v.findViewById(R.id.tv_titulo);
            entrega = v.findViewById(R.id.tv_entrega);
            contagem = v.findViewById(R.id.tv_partes);
            barra = v.findViewById(R.id.barra);
        }
    }
}
