
package com.aurea.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class MainActivity extends Activity {

    private TextToSpeech voz;
    private TextView status;
    private boolean vozPronta = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(35, 35, 35, 35);
        layout.setBackgroundColor(Color.rgb(250, 248, 255));

        TextView logo = new TextView(this);
        logo.setText("AUREA");
        logo.setTextSize(42);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setTextColor(Color.rgb(112, 65, 180));
        logo.setGravity(Gravity.CENTER);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Sua assistente pessoal");
        subtitulo.setTextSize(17);
        subtitulo.setTextColor(Color.DKGRAY);
        subtitulo.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("\nEstou pronta para você.");
        status.setTextSize(16);
        status.setTextColor(Color.rgb(90, 70, 120));
        status.setGravity(Gravity.CENTER);

        Button microfone = new Button(this);
        microfone.setText("🎙 FALAR COM A AUREA");
        microfone.setTextSize(16);
        microfone.setTextColor(Color.WHITE);

        GradientDrawable fundo = new GradientDrawable();
        fundo.setColor(Color.rgb(112, 65, 180));
        fundo.setCornerRadius(50);
        microfone.setBackground(fundo);

        layout.addView(logo);
        layout.addView(subtitulo);
        layout.addView(status);
        layout.addView(microfone);

        setContentView(layout);

        voz = new TextToSpeech(this, resultado -> {
            if (resultado == TextToSpeech.SUCCESS) {
                int idioma = voz.setLanguage(
                    new Locale("pt", "BR")
                );

                vozPronta = idioma != TextToSpeech.LANG_MISSING_DATA
                    && idioma != TextToSpeech.LANG_NOT_SUPPORTED;

                if (vozPronta) {
                    falar("Olá! Eu sou a AUREA. Como posso ajudar?");
                }
            }
        });

        microfone.setOnClickListener(v -> ouvir());
    }

    private void falar(String mensagem) {
        if (vozPronta) {
            voz.speak(
                mensagem,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "AUREA"
            );
        }
    }

    private void ouvir() {
        Intent intent = new Intent(
            RecognizerIntent.ACTION_RECOGNIZE_SPEECH
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE,
            "pt-BR"
        );

        intent.putExtra(
            RecognizerIntent.EXTRA_PROMPT,
            "Estou ouvindo..."
        );

        try {
            startActivityForResult(intent, 100);
            status.setText("Estou ouvindo você...");
        } catch (Exception e) {
            falar("Não encontrei um serviço de reconhecimento de voz.");
            status.setText("Reconhecimento de voz indisponível.");
        }
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK
            && data != null) {

            ArrayList<String> resultados =
                data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS
                );

            if (resultados != null && !resultados.isEmpty()) {
                executarComando(resultados.get(0).toLowerCase());
            }
        }
    }

    private void executarComando(String comando) {

        status.setText("Você disse: " + comando);

        if (comando.contains("olá")
            || comando.contains("oi aurea")) {

            falar("Olá! Que bom falar com você.");

        } else if (comando.contains("horas")) {

            String hora = new SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(new Date());

            falar("Agora são " + hora);

        } else if (comando.contains("configurações")) {

            falar("Abrindo configurações.");
            startActivity(new Intent(Settings.ACTION_SETTINGS));

        } else if (comando.contains("câmera")
            || comando.contains("camera")) {

            falar("Abrindo câmera.");
            try {
                startActivity(
                    new Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                );
            } catch (Exception e) {
                falar("Não consegui abrir a câmera.");
            }

        } else if (comando.contains("navegador")
            || comando.contains("internet")) {

            falar("Abrindo a internet.");
            Intent navegador = new Intent(
                Intent.ACTION_VIEW,
                android.net.Uri.parse("https://www.google.com")
            );
            startActivity(navegador);

        } else if (comando.contains("seu nome")) {

            falar("Meu nome é AUREA. Sou sua assistente pessoal.");

        } else {

            falar("Ainda estou aprendendo esse comando.");
        }
    }

    @Override
    protected void onDestroy() {
        if (voz != null) {
            voz.stop();
            voz.shutdown();
        }
        super.onDestroy();
    }
}
