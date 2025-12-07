package com.unimus.apitodo;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog; // Import untuk Dialog
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    EditText inputTodo;
    Button btnAdd;
    RecyclerView rvTodo;
    TodoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi View
        inputTodo = findViewById(R.id.inputTodo);
        btnAdd = findViewById(R.id.btnAdd);
        rvTodo = findViewById(R.id.rvTodo);

        // Setup RecyclerView
        rvTodo.setLayoutManager(new LinearLayoutManager(this));

        // Pasang adapter kosong dulu
        adapter = new TodoAdapter(new ArrayList<>(), this);
        rvTodo.setAdapter(adapter);

        // Load data awal
        loadTodo();

        // Event Klik Tombol Tambah
        btnAdd.setOnClickListener(v -> processAddTodo());
    }

    private void processAddTodo() {
        // 1. Ambil teks dan buang spasi
        String title = inputTodo.getText().toString().trim();

        // 2. VALIDASI INPUT: Cek apakah kosong
        if (title.isEmpty()) {
            inputTodo.setError("Tugas tidak boleh kosong!");
            inputTodo.requestFocus();
            return; // Berhenti, jangan munculkan dialog konfirmasi
        }

        // 3. VALIDASI KONFIRMASI: Munculkan Dialog "Yakin Tambah?"
        new AlertDialog.Builder(this)
                .setTitle("Konfirmasi Tambah")
                .setMessage("Apakah Anda yakin ingin menambah tugas: '" + title + "'?")
                .setPositiveButton("Ya", (dialog, which) -> {
                    // Jika pilih YA, baru jalankan simpan ke API
                    saveToApi(title);
                })
                .setNegativeButton("Batal", null) // Jika Batal, tutup dialog
                .show();
    }

    // Method khusus untuk request ke API (Dipanggil jika user pilih YA)
    private void saveToApi(String title) {
        ApiClient.getService().addTodo(title).enqueue(new Callback<BasicResponse>() {
            @Override
            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Berhasil menambah data", Toast.LENGTH_SHORT).show();
                    inputTodo.setText(""); // Kosongkan kolom input
                    inputTodo.setError(null);
                    loadTodo(); // Refresh data
                }
            }

            @Override
            public void onFailure(Call<BasicResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Gagal koneksi: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Method untuk memuat data list
    public void loadTodo() {
        ApiClient.getService().getTodo().enqueue(new Callback<TodoResponse>() {
            @Override
            public void onResponse(Call<TodoResponse> call, Response<TodoResponse> r) {
                if (r.isSuccessful() && r.body() != null && r.body().status) {
                    adapter.setData(r.body().getData());
                }
            }

            @Override
            public void onFailure(Call<TodoResponse> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Gagal memuat data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}