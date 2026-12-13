
package com.aurea.assistant;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;

import org.json.*;
import java.net.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {

    private TextView chat, status;
    private EditText input;
    private TextToSpeech voice;
    private boolean voiceReady = false;
    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();
    private final JSONArray history = new JSONArray();

    private static final String MODEL = "gemini-3.8-flash";
    private static final String PREFS = "aurea_settings";

    private String apiKey() {
        return getSharedPreferences(PREFS, 0)
                .getString("api_key", "");
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setGravity(Gravity.CENTER);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(Color.rgb(17, 10, 30));

        TextView logo = new TextView(this);
        logo.setText("✦ AUREA");
        logo.setTextSize(34);
        logo.setTypeface(null, Typeface.BOLD);
        logo.setTextColor(Color.rgb(190, 145, 255));
        logo.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Sua inteligência artificial pessoal");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);

        TextView orb = new TextView(this);
        orb.setText("✧");
        orb.setTextSize(85);
        orb.setTextColor(Color.rgb(180, 100, 255));
        orb.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Estou pronta para conversar.");
        status.setTextColor(Color.LTGRAY);
        status.setGravity(Gravity.CENTER);

        chat = new TextView(this);
        chat.setTextColor(Color.WHITE);
        chat.setTextSize(16);
        chat.setPadding(12, 12, 12, 12);
        chat.setText("AUREA: Olá! Que bom ter você aqui. 💜\n\n");

        ScrollView scroll = new ScrollView(this);
        scroll.addView(chat);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setHint("Converse comigo...");
        input.setHintTextColor(Color.LTGRAY);
        input.setTextColor(Color.WHITE);
        input.setPadding(15, 10, 15, 10);
        input.setBackgroundColor(Color.rgb(55, 35, 75));

        Button send = new Button(this);
        send.setText("ENVIAR");
        send.setOnClickListener(v -> sendMessage());

        Button mic = new Button(this);
        mic.setText("🎙 FALAR");
        mic.setOnClickListener(v -> listen());

        Button settings = new Button(this);
        settings.setText("⚙ CONFIGURAR IA");
        settings.setOnClickListener(v -> configure());

        root.addView(logo);
        root.addView(subtitle);
        root.addView(orb, new LinearLayout.LayoutParams(-1, 140));
        root.addView(status);
        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));
        root.addView(input);
        root.addView(send);
        root.addView(mic);
        root.addView(settings);

        setContentView(root);

        voice = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) {
                int r = voice.setLanguage(new Locale("pt", "BR"));
                voiceReady = r != TextToSpeech.LANG_MISSING_DATA
                        && r != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });

        if (apiKey().isEmpty()) {
            status.setText("Configure sua inteligência artificial.");
        }
    }

    private void configure() {
        EditText key = new EditText(this);
        key.setSingleLine(true);
        key.setHint("Cole sua chave da API");
        key.setInputType(129);
        key.setText(apiKey());

        new AlertDialog.Builder(this)
                .setTitle("Conectar o cérebro da AUREA")
                .setMessage("A chave será salva somente neste aparelho.")
                .setView(key)
                .setPositiveButton("SALVAR", (d, w) -> {
                    getSharedPreferences(PREFS, 0)
                            .edit()
                            .putString("api_key",
                                    key.getText().toString().trim())
                            .apply();
                    status.setText("Configuração salva.");
                    speak("Estou pronta para conversar.");
                })
                .setNeutralButton("CRIAR CHAVE", (d, w) -> {
                    Intent i = new Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse(
                                    "https://aistudio.google.com/app/apikey"));
                    startActivity(i);
                })
                .setNegativeButton("CANCELAR", null)
                .show();
    }

    private void sendMessage() {
        String message = input.getText().toString().trim();
        if (message.isEmpty()) return;

        if (apiKey().isEmpty()) {
            configure();
            return;
        }

        chat.append("VOCÊ: " + message + "\n\n");
        input.setText("");
        status.setText("AUREA está pensando...");

        ((InputMethodManager) getSystemService(
                INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(input.getWindowToken(), 0);

        executor.execute(() -> {
            try {
                String answer = askAI(message);

                runOnUiThread(() -> {
                    chat.append("AUREA: " + answer + "\n\n");
                    status.setText("Estou ouvindo você.");
                    speak(answer);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    status.setText("Falha na conexão.");
                    chat.append("AUREA: Não consegui conectar. "
                            + "Confira sua internet e sua chave.\n\n");
                });
            }
        });
    }

    private String askAI(String message) throws Exception {

        history.put(new JSONObject()
                .put("role", "user")
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", message))));

        JSONObject body = new JSONObject();

        body.put("systemInstruction",
                new JSONObject().put("parts",
                        new JSONArray().put(new JSONObject().put(
                                "text",
                                "Você é AUREA, uma inteligência artificial "
                                + "pessoal feminina. Sua personalidade é "
                                + "inteligente, natural, elegante e "
                                + "levemente descontraída. Fale em "
                                + "português brasileiro. Entenda o contexto "
                                + "e mantenha uma conversa natural. "
                                + "Nunca diga que executou ações que "
                                + "não realizou."))));

        body.put("contents", history);
        body.put("generationConfig",
                new JSONObject().put("maxOutputTokens", 900));

        URL url = new URL(
                "https://generativelanguage.googleapis.com/v1beta/models/"
                + MODEL + ":generateContent");

        HttpURLConnection connection =
                (HttpURLConnection) url.openConnection();

        connection.setRequestMethod("POST");
        connection.setConnectTimeout(20000);
        connection.setReadTimeout(45000);
        connection.setDoOutput(true);

        connection.setRequestProperty(
                "Content-Type", "application/json");
        connection.setRequestProperty(
                "x-goog-api-key", apiKey());

        OutputStream out = connection.getOutputStream();
        out.write(body.toString().getBytes(StandardCharsets.UTF_8));
        out.close();

        int code = connection.getResponseCode();

        InputStream stream = code >= 200 && code < 300
                ? connection.getInputStream()
                : connection.getErrorStream();

        BufferedReader reader = new BufferedReader(
                new InputStreamReader(stream, StandardCharsets.UTF_8));

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            response.append(line);
        }

        reader.close();
        connection.disconnect();

        JSONObject json = new JSONObject(response.toString());

        if (code < 200 || code >= 300) {
            throw new Exception("Erro da API: " + code);
        }

        JSONArray candidates = json.getJSONArray("candidates");
        JSONArray parts = candidates.getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts");

        String answer = parts.getJSONObject(0).getString("text");

        history.put(new JSONObject()
                .put("role", "model")
                .put("parts", new JSONArray().put(
                        new JSONObject().put("text", answer))));

        return answer;
    }

    private void listen() {
        Intent intent = new Intent(
                RecognizerIntent.ACTION_RECOGNIZE_SPEECH);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);

        intent.putExtra(
                RecognizerIntent.EXTRA_LANGUAGE, "pt-BR");

        intent.putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                "AUREA está ouvindo...");

        try {
            startActivityForResult(intent, 100);
        } catch (Exception e) {
            status.setText("Microfone indisponível.");
        }
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK
                && data != null) {

            ArrayList<String> results =
                    data.getStringArrayListExtra(
                            RecognizerIntent.EXTRA_RESULTS);

            if (results != null && !results.isEmpty()) {
                input.setText(results.get(0));
                sendMessage();
            }
        }
    }

    private void speak(String message) {
        if (voiceReady) {
            voice.speak(message,
                    TextToSpeech.QUEUE_FLUSH, null, "AUREA");
        }
    }

    @Override
    protected void onDestroy() {
        if (voice != null) {
            voice.stop();
            voice.shutdown();
        }
        executor.shutdownNow();
        super.onDestroy();
    }
}
