package com.minhaagenda.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;

public class MainActivity extends AppCompatActivity {

    public static final String EXTRA_AUTOCUIDADO = "abrirAutocuidado";
    public static final String EXTRA_ACADEMICAS = "abrirAcademicas";
    private static final String ESTADO_TITULO = "titulo";

    private final ActivityResultLauncher<String> pedirPermissao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), ok -> {
                if (!ok) {
                    Toast.makeText(this, "Sem a permissão, os lembretes não aparecem. "
                            + "Ative nas configurações do app.", Toast.LENGTH_LONG).show();
                }
            });

    private DrawerLayout drawer;
    private MaterialToolbar toolbar;
    private int telaAtual = R.id.nav_calendario;

    private static final String ESTADO_TELA = "tela";
    private static final int[] ITENS_MENU = {R.id.nav_calendario, R.id.nav_autocuidado,
            R.id.nav_academico, R.id.nav_entretenimento};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawer = findViewById(R.id.drawer_layout);
        toolbar.setNavigationIcon(R.drawable.ic_menu);
        toolbar.setNavigationContentDescription(R.string.abrir_menu);
        toolbar.setNavigationOnClickListener(v -> drawer.openDrawer(GravityCompat.START));

        findViewById(R.id.menu_lateral).setClipToOutline(true);
        for (int id : ITENS_MENU) {
            findViewById(id).setOnClickListener(v -> {
                abrirTela(v.getId());
                drawer.closeDrawer(GravityCompat.START);
            });
        }

        // A capivara é opcional: aparece se existir um arquivo "capivara" nos drawables.
        int capivara = getResources().getIdentifier("capivara", "drawable", getPackageName());
        if (capivara != 0) {
            ((ImageView) findViewById(R.id.img_capivara)).setImageResource(capivara);
        }

        findViewById(R.id.btn_hoje).setOnClickListener(v -> {
            Fragment atual = getSupportFragmentManager().findFragmentById(R.id.conteudo);
            if (atual instanceof HomeFragment) ((HomeFragment) atual).irParaHoje();
        });

        // Botão voltar: fecha o menu se estiver aberto
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        if (savedInstanceState == null) {
            boolean autocuidado = getIntent().getBooleanExtra(EXTRA_AUTOCUIDADO, false);
            int tela = autocuidado ? R.id.nav_autocuidado : R.id.nav_calendario;
            if (getIntent().getBooleanExtra(EXTRA_ACADEMICAS, false)) tela = R.id.nav_academico;
            abrirTela(tela);
        } else {
            marcarMenu(savedInstanceState.getInt(ESTADO_TELA, R.id.nav_calendario));
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(savedInstanceState.getCharSequence(ESTADO_TITULO));
            }
        }

        Notificacoes.criarCanal(this);
        Agendador.reagendarTudo(this, false);
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pedirPermissao.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putCharSequence(ESTADO_TITULO, toolbar.getTitle());
        outState.putInt(ESTADO_TELA, telaAtual);
    }

    /** Toque numa notificação com o app já aberto. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent.getBooleanExtra(EXTRA_AUTOCUIDADO, false)) {
            abrirTela(R.id.nav_autocuidado);
        } else if (intent.getBooleanExtra(EXTRA_ACADEMICAS, false)) {
            abrirTela(R.id.nav_academico);
        }
    }

    /** Destaca o item do menu e mostra o botão "ir para hoje" só no calendário. */
    private void marcarMenu(int idMenu) {
        telaAtual = idMenu;
        for (int id : ITENS_MENU) {
            LinearLayout item = findViewById(id);
            item.setSelected(id == idMenu);
            ((TextView) item.getChildAt(1)).setTypeface(ResourcesCompat.getFont(this,
                    id == idMenu ? R.font.inter_semibold : R.font.inter_medium));
        }
        findViewById(R.id.btn_hoje)
                .setVisibility(idMenu == R.id.nav_calendario ? View.VISIBLE : View.GONE);
    }

    private void abrirTela(int idMenu) {
        Fragment fragment;
        String titulo;
        marcarMenu(idMenu);

        if (idMenu == R.id.nav_autocuidado) {
            titulo = getString(R.string.titulo_autocuidado);
            fragment = new AutocuidadoFragment();
        } else if (idMenu == R.id.nav_academico) {
            titulo = getString(R.string.titulo_academicas);
            fragment = new AcademicasFragment();
        } else if (idMenu == R.id.nav_entretenimento) {
            titulo = getString(R.string.titulo_entretenimento);
            fragment = new EntretenimentoFragment();
        } else {
            titulo = getString(R.string.titulo_calendario);
            fragment = new HomeFragment();
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titulo);
        }
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.conteudo, fragment)
                .commit();
    }
}
