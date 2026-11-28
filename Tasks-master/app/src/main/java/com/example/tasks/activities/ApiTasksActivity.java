package com.example.tasks.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.example.tasks.R;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Exemple réseau : GET REST, lecture JSON dans un thread secondaire, affichage sur le thread UI. */
public class ApiTasksActivity extends AppCompatActivity {
    private ProgressBar progressBar;
    private TextView statusText;
    private ListView apiListView;
    private final ArrayList<String> apiTasks = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState); setContentView(R.layout.activity_api_tasks);
        progressBar = findViewById(R.id.apiProgress); statusText = findViewById(R.id.apiStatus); apiListView = findViewById(R.id.apiListView);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, apiTasks); apiListView.setAdapter(adapter);
        findViewById(R.id.retryApiButton).setOnClickListener(v -> loadFromApi());
        loadFromApi();
    }

    private void loadFromApi() {
        progressBar.setVisibility(ProgressBar.VISIBLE); statusText.setText("Chargement des tâches depuis le serveur...");
        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL("https://jsonplaceholder.typicode.com/todos?_limit=10");
                connection = (HttpURLConnection) url.openConnection(); connection.setRequestMethod("GET");
                connection.setConnectTimeout(10000); connection.setReadTimeout(10000);
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) throw new Exception("Code HTTP : " + code);
                InputStream stream = connection.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
                StringBuilder jsonText = new StringBuilder(); String line;
                while ((line = reader.readLine()) != null) jsonText.append(line);
                reader.close();
                JSONArray array = new JSONArray(jsonText.toString());
                ArrayList<String> result = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) {
                    JSONObject object = array.getJSONObject(i);
                    String title = object.getString("title"); boolean completed = object.getBoolean("completed");
                    result.add((completed ? "✓ " : "○ ") + title);
                }
                mainHandler.post(() -> {
                    apiTasks.clear(); apiTasks.addAll(result); adapter.notifyDataSetChanged();
                    progressBar.setVisibility(ProgressBar.GONE); statusText.setText("Données reçues depuis l'API REST (JSONPlaceholder).");
                });
            } catch (Exception e) {
                mainHandler.post(() -> { progressBar.setVisibility(ProgressBar.GONE); statusText.setText("Échec du chargement : vérifiez Internet puis réessayez.\n" + e.getMessage()); });
            } finally { if (connection != null) connection.disconnect(); }
        });
    }
    @Override protected void onDestroy() { executor.shutdownNow(); super.onDestroy(); }
}
