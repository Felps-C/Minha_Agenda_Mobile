package com.minhaagenda.app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

/**
 * Tela provisória das abas. Será substituída por telas reais nas próximas etapas.
 */
public class EmConstrucaoFragment extends Fragment {

    private static final String ARG_TITULO = "titulo";

    public static EmConstrucaoFragment novo(String titulo) {
        EmConstrucaoFragment f = new EmConstrucaoFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TITULO, titulo);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_em_construcao, container, false);
        TextView titulo = v.findViewById(R.id.titulo_tela);
        Bundle args = getArguments();
        titulo.setText(args != null ? args.getString(ARG_TITULO, "") : "");
        return v;
    }
}
