package com.example.ac2filmes.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.ac2filmes.models.Filme;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class FilmeAdapter extends RecyclerView.Adapter<FilmeAdapter.ViewHolder> {

    private List<Filme> filmes;

    public FilmeAdapter(List<Filme> filmes) {
        this.filmes = filmes;
    }

    public interface OnItemClickListener {
        void onItemClick(Filme filme);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }


    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(v);
    }


    @Override
    public void onBindViewHolder(ViewHolder holder, int pos) {
        Filme f = filmes.get(pos);
        holder.txt1.setText(f.getTitulo());
        holder.txt2.setText(String.format("Ano: %s | Nota: %s | Gênero: %s",
                f.getDataLancamento(), f.getNota(), f.getGenero()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(f);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            deletarFilme(f.getId(), holder.getBindingAdapterPosition(), v);
            return true;
        });
    }

    private void deletarFilme(String idDocumento, int position, View view) {
        FirebaseFirestore.getInstance().collection("filmes")
                .document(idDocumento)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    filmes.remove(position);
                    notifyItemRemoved(position);
                    Toast.makeText(view.getContext(), "Filme deletado!", Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public int getItemCount() {
        return filmes.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView txt1, txt2;
        public ViewHolder(View itemView) {
            super(itemView);
            txt1 = itemView.findViewById(android.R.id.text1);
            txt2 = itemView.findViewById(android.R.id.text2);
        }
    }






}
