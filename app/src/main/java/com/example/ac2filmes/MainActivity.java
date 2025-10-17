package com.example.ac2filmes;

import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ac2filmes.adapters.FilmeAdapter;
import com.example.ac2filmes.models.Filme;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    private List<Filme> listaFilmes = new ArrayList<>();

    private EditText edtTitulo, edtDiretor, edtAnoLancamento, edtNotaPessoal, edtGenero, edtFiltroGenero;

    private CheckBox checkBoxVistoCinema;

    private RecyclerView recyclerViewFilmes;

    private FilmeAdapter adapter;

    private Filme filmeEditando = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        db = FirebaseFirestore.getInstance();
        edtTitulo = findViewById(R.id.edtTitulo);
        edtDiretor = findViewById(R.id.edtDiretor);
        edtAnoLancamento = findViewById(R.id.edtAnoLancamento);
        edtNotaPessoal = findViewById(R.id.edtNotaPessoal);
        edtGenero = findViewById(R.id.edtGenero);
        checkBoxVistoCinema = findViewById(R.id.checkBoxVistoCinema);
        recyclerViewFilmes = findViewById(R.id.recyclerViewFilmes);
        recyclerViewFilmes.setLayoutManager(new LinearLayoutManager(this));
        adapter = new FilmeAdapter(listaFilmes);
        recyclerViewFilmes.setAdapter(adapter);
        findViewById(R.id.btnSalvar).setOnClickListener(v -> salvarFilme());
        carregarFilmes();

        edtFiltroGenero = findViewById(R.id.edtFiltroGenero);
        Button btnFiltrar = findViewById(R.id.btnFiltrar);

        btnFiltrar.setOnClickListener(v -> {
            String generoFiltro = edtFiltroGenero.getText().toString().trim();
            carregarFilmesGenero(generoFiltro);
        });
    }

    private void carregarFilmes() {
        db.collection("filmes")
                .get()
                .addOnSuccessListener(query -> {
                    listaFilmes.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Filme f = doc.toObject(Filme.class);
                        f.setId(doc.getId());
                        listaFilmes.add(f);
                    }
                    adapter.notifyDataSetChanged();
                });
        adapter.setOnItemClickListener(filme -> {
            edtTitulo.setText(filme.getTitulo());
            edtDiretor.setText(filme.getDiretor());
            edtAnoLancamento.setText(String.valueOf(filme.getDataLancamento()));
            edtNotaPessoal.setText(String.valueOf(filme.getNota()));
            edtGenero.setText(filme.getGenero());
            checkBoxVistoCinema.setChecked(filme.isVisto());
            filmeEditando = filme;
            ((Button) findViewById(R.id.btnSalvar)).setText("Atualizar filme");
        });
    }

    private void carregarFilmesGenero(String generoFiltro) {
        db.collection("filmes")
                .get()
                .addOnSuccessListener(query -> {
                    listaFilmes.clear();
                    for (QueryDocumentSnapshot doc : query) {
                        Filme f = doc.toObject(Filme.class);
                        f.setId(doc.getId());

                        if (generoFiltro.isEmpty() ||
                                f.getGenero().equalsIgnoreCase(generoFiltro)) {
                            listaFilmes.add(f);
                        }
                    }
                    adapter.notifyDataSetChanged();

                    if (listaFilmes.isEmpty()) {
                        Toast.makeText(this, "Nenhum filme com esse genêro encontrado!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Erro ao carregar filmes", Toast.LENGTH_SHORT).show());
    }

    private void limparCampos() {
        edtTitulo.setText("");
        edtDiretor.setText("");
        edtAnoLancamento.setText("");
        edtNotaPessoal.setText("");
        edtGenero.setText("");
        checkBoxVistoCinema.setChecked(false);
        filmeEditando = null;
        ((Button) findViewById(R.id.btnSalvar)).setText("Salvar filme");
    }

    private void salvarFilme(){
        String titulo = edtTitulo.getText().toString();
        String diretor = edtDiretor.getText().toString();
        int dataLancamento = Integer.parseInt(edtAnoLancamento.getText().toString());
        int nota = Integer.parseInt(edtNotaPessoal.getText().toString());
        String genero = edtGenero.getText().toString();
        boolean visto = checkBoxVistoCinema.isChecked();

        if(filmeEditando == null){
            Filme filme = new Filme(null,titulo,diretor,dataLancamento,nota,genero,visto);
            db.collection("filmes").add(filme).addOnSuccessListener(doc ->{
                filme.setId(doc.getId());
                Toast.makeText(this,"Filme Salvo com Sucesso!", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarFilmes();
            });
        } else{
            filmeEditando.setTitulo(titulo);
            filmeEditando.setDiretor(diretor);
            filmeEditando.setDataLancamento(dataLancamento);
            filmeEditando.setNota(nota);
            filmeEditando.setGenero(genero);
            filmeEditando.setVisto(visto);
            db.collection("filmes").document(filmeEditando.getId()).set(filmeEditando).addOnSuccessListener(aVoid ->{ int position = listaFilmes.indexOf(filmeEditando);
                Toast.makeText(this, "Filme atualizado!", Toast.LENGTH_SHORT).show();
                limparCampos();
                carregarFilmes();
            });
        }
    }
}