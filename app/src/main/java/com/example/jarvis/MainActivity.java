package com.example.jarvis;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final Locale BANGLA = new Locale("bn", "BD");

    private TextToSpeech tts;
    private boolean ttsReady = false;
    private ActivityResultLauncher<Intent> speechLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1) বাংলা কথা বলার ইঞ্জিন চালু
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(BANGLA);
                ttsReady = (result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED);
                if (ttsReady) {
                    speak(getString(R.string.hello));
                } else {
                    toast(getString(R.string.no_bangla_voice));
                }
            }
        });

        // 2) ভয়েস শোনার ফলাফল এখানে আসবে (কোনো permission লাগে না)
        speechLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        ArrayList<String> texts = result.getData()
                                .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                        if (texts != null && !texts.isEmpty()) {
                            String reply = getString(R.string.you_said, texts.get(0));
                            toast(reply);
                            speak(reply);
                        }
                    }
                });

        // 3) তিনটি বোতাম
        Button btnTalk = findViewById(R.id.btnTalk);
        Button btnTasks = findViewById(R.id.btnTasks);
        Button btnCctv = findViewById(R.id.btnCctv);

        btnTalk.setOnClickListener(v -> startListening());

        btnTasks.setOnClickListener(v -> {
            toast(getString(R.string.soon_tasks));
            speak(getString(R.string.soon_tasks));
        });

        btnCctv.setOnClickListener(v -> {
            toast(getString(R.string.soon_cctv));
            speak(getString(R.string.soon_cctv));
        });
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "bn-BD");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.listening));
        try {
            speechLauncher.launch(intent);
        } catch (ActivityNotFoundException e) {
            toast(getString(R.string.no_speech_app));
        }
    }

    private void speak(String text) {
        if (ttsReady) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis");
        }
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
