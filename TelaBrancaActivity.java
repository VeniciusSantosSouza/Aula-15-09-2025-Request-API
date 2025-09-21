package com.example.chamadosuporte;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TelaBrancaActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final String API_URL = "https://fakestoreapi.com/users";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_branca);

        Button btnGetUsers = findViewById(R.id.btnGetUsers);

        btnGetUsers.setOnClickListener(v -> carregarUsuarios());
    }

    private void carregarUsuarios() {
        executor.execute(() -> {
            try {
                URL url = new URL(API_URL);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                InputStream inputStream = connection.getInputStream();
                Scanner scanner = new Scanner(inputStream).useDelimiter("\\A");
                final String response = scanner.hasNext() ? scanner.next() : "";

                runOnUiThread(() -> {
                    Toast.makeText(this, "Usuários carregados com sucesso!", Toast.LENGTH_LONG).show();
                    Log.d("API_RESPONSE", response);
                });

                connection.disconnect();
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this, "Erro ao carregar usuários: " + e.getMessage(), Toast.LENGTH_LONG).show());
                Log.e("API_ERROR", "Erro ao conectar", e);
            }
        });
    }
}
