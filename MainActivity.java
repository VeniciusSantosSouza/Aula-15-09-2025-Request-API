package com.example.chamadosuporte;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    EditText etEmail, etSenha;
    CheckBox cbSalvar;
    Button btnLogin;
    DBHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.i("VENICIUS", "pasei oncriate");

        etEmail = findViewById(R.id.etEmail);
        etSenha = findViewById(R.id.etSenha);
        cbSalvar = findViewById(R.id.cbSalvar);
        btnLogin = findViewById(R.id.btnLogin);
        db = new DBHelper(this);

        // Se já tem login salvo
        String[] user = db.getUser();
        if (user != null) {
            etEmail.setText(user[0]);
            etSenha.setText(user[1]);
            doLogin(user[0], user[1], false);
        }

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String senha = etSenha.getText().toString();
            doLogin(email, senha, cbSalvar.isChecked());
        });
    }

    @SuppressWarnings("resource")
    private void doLogin(String email, String senha, boolean salvar) {
        ExecutorService executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {

            String result = loginRequest(email, senha);
            Log.i("VENICIUS", "passei no metodo do login" + result);

            runOnUiThread(() -> {
                if (result != null) {
                    if (salvar) db.saveUser(email, senha);

                    startActivity(new Intent(MainActivity.this, TelaBrancaActivity.class));
                    finish();
                } else {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Erro")
                            .setMessage("Login falhou")
                            .setPositiveButton("OK", null)
                            .show();
                }

                // ✅ Fecha o executor após o uso
                executor.shutdown();
            });
        });
    }

    private String loginRequest(String email, String senha) {
        try {
            URL url = new URL("https://fakestoreapi.com/auth/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            // Montando o corpo da requisição
            JSONObject body = new JSONObject();
            body.put("username", email); // API usa "username" e não "email"
            body.put("password", senha);

            // Enviando os dados
            OutputStream os = conn.getOutputStream();
            os.write(body.toString().getBytes());
            os.flush();
            os.close();

            int code = conn.getResponseCode();
            Log.i("VENICIUS", "response code: " + code);
            if (code == 201) {
                Scanner sc = new Scanner(conn.getInputStream());
                StringBuilder sb = new StringBuilder();
                while (sc.hasNext()) {
                    sb.append(sc.nextLine());
                }
                sc.close();
                return sb.toString();
            } else {
                return null;
            }
        } catch (Exception e) {
            Log.e("LoginError", "Erro ao fazer login", e);
            return null;
        }
    }
}
