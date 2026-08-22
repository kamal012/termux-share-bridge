package com.stoner.bridge;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.Toast;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (!Intent.ACTION_SEND.equals(intent.getAction())) {
            return;
        }

        String text = intent.getStringExtra(Intent.EXTRA_TEXT);

        if (text == null || text.trim().isEmpty()) {
            Toast.makeText(this, "No text received", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        new Thread(() -> sendToTermux(text.trim())).start();
    }

    private void sendToTermux(String command) {
        try {
            URL url = new URL("http://127.0.0.1:8766/command");
            HttpURLConnection connection =
                    (HttpURLConnection) url.openConnection();

            connection.setRequestMethod("POST");
            connection.setRequestProperty(
                    "Content-Type", "application/json; charset=UTF-8"
            );
            connection.setDoOutput(true);

            String json = "{\"command\":\"" +
                    command
                            .replace("\\", "\\\\")
                            .replace("\"", "\\\"")
                            .replace("\n", "\\n")
                            .replace("\r", "\\r") +
                    "\"}";

            try (OutputStream os = connection.getOutputStream()) {
                os.write(json.getBytes("UTF-8"));
            }

            int code = connection.getResponseCode();

            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        "Sent to Termux: HTTP " + code,
                        Toast.LENGTH_SHORT
                ).show();
                finish();
            });

            connection.disconnect();

        } catch (Exception e) {
            runOnUiThread(() -> {
                Toast.makeText(
                        this,
                        "Termux connection failed: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();
                finish();
            });
        }
    }
}
