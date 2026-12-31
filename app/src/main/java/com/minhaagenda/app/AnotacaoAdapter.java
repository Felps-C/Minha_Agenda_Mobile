package com.minhaagenda.app;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Lista as anotações do dia escolhido. */
public class AnotacaoAdapter extends RecyclerView.Adapter<AnotacaoAdapter.VH> {

    public interface Listener {
        void aoClicar(Anotacao anotacao);
    }

    private List<Anotacao> itens = new ArrayList<>();
    private final Listener listener;

    public AnotacaoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void definir(List<Anotacao> novos) {
        itens = novos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_anotacao, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Anotacao a = itens.get(position);
        Tipo tipo = Tipo.de(a.tipo);
        h.titulo.setText(a.titulo);
        h.detalhe.setText(a.hora + " · " + tipo.rotulo);
        h.barra.setBackgroundColor(h.itemView.getContext().getColor(tipo.cor));
        h.itemView.setOnClickListener(v -> listener.aoClicar(a));
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final View barra;
        final TextView titulo;
        final TextView detalhe;

        VH(@NonNull View v) {
            super(v);
            barra = v.findViewById(R.id.barra);
            titulo = v.findViewById(R.id.tv_titulo);
            detalhe = v.findViewById(R.id.tv_detalhe);
        }
    }
}
