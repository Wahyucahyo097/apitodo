package com.unimus.apitodo;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.ViewHolder> {

    List<Todo> list;
    Context context;

    // Constructor menerima Context untuk menampilkan Toast/Dialog
    public TodoAdapter(List<Todo> list, Context context) {
        this.list = list;
        this.context = context;
    }

    // Method untuk update data dari MainActivity saat refresh
    public void setData(List<Todo> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.title.setText(list.get(position).getTitle());

        // --- KLIK ITEM UNTUK EDIT ---
        holder.itemView.setOnClickListener(v -> {
            AlertDialog.Builder dialog = new AlertDialog.Builder(context);
            dialog.setTitle("Edit Tugas");

            final EditText input = new EditText(context);
            input.setText(list.get(position).getTitle());
            dialog.setView(input);

            dialog.setPositiveButton("Update", (d, w) -> {
                String newTitle = input.getText().toString().trim();

                // Validasi Edit: Tidak boleh kosong
                if(newTitle.isEmpty()){
                    Toast.makeText(context, "Tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                    return;
                }

                ApiClient.getService().updateTodo(list.get(position).getId(), newTitle)
                        .enqueue(new Callback<BasicResponse>() {
                            @Override
                            public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                                if (response.isSuccessful()) {
                                    list.get(position).setTitle(newTitle);
                                    notifyItemChanged(position);
                                    Toast.makeText(context, "Update Berhasil", Toast.LENGTH_SHORT).show();
                                }
                            }

                            @Override
                            public void onFailure(Call<BasicResponse> call, Throwable t) {
                                Toast.makeText(context, "Gagal Update", Toast.LENGTH_SHORT).show();
                            }
                        });
            });

            dialog.setNegativeButton("Batal", null);
            dialog.show();
        });

        // --- KLIK TOMBOL DELETE DENGAN KONFIRMASI ---
        holder.btnDelete.setOnClickListener(v -> {
            // MUNCULKAN DIALOG KONFIRMASI
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Data")
                    .setMessage("Yakin mau hapus tugas ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {
                        // JIKA PILIH YA, BARU PANGGIL API
                        deleteItem(position);
                    })
                    .setNegativeButton("Tidak", null)
                    .show();
        });
    }

    // Method Delete dipisah agar rapi
    private void deleteItem(int position) {
        ApiClient.getService().deleteTodo(list.get(position).getId())
                .enqueue(new Callback<BasicResponse>() {
                    @Override
                    public void onResponse(Call<BasicResponse> call, Response<BasicResponse> response) {
                        if (response.isSuccessful()) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                            Toast.makeText(context, "Data terhapus", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<BasicResponse> call, Throwable t) {
                        Toast.makeText(context, "Gagal menghapus", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        ImageView btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtTitle);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}