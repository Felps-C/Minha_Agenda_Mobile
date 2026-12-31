package com.minhaagenda.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.View;

import com.google.android.material.chip.Chip;

/** Aparência das "pílulas" de escolha, igual à do protótipo. */
public final class Estilo {

    private Estilo() {
    }

    public static Chip chip(Context ctx, String texto, int corMarcado) {
        int branco = ctx.getColor(R.color.branco);
        int[][] estados = {{android.R.attr.state_checked}, {}};
        float d = ctx.getResources().getDisplayMetrics().density;

        Chip chip = new Chip(ctx);
        chip.setId(View.generateViewId());
        chip.setText(texto);
        chip.setTextAppearance(R.style.TextoChip);
        chip.setCheckable(true);
        chip.setCheckedIconVisible(false);
        chip.setEnsureMinTouchTargetSize(false);
        chip.setChipMinHeight(35 * d);
        chip.setChipBackgroundColor(new ColorStateList(estados, new int[]{corMarcado, branco}));
        chip.setTextColor(new ColorStateList(estados,
                new int[]{branco, ctx.getColor(R.color.texto)}));
        chip.setChipStrokeColor(new ColorStateList(estados,
                new int[]{corMarcado, ctx.getColor(R.color.roxo_borda)}));
        chip.setChipStrokeWidth(1.5f * d);
        return chip;
    }
}
