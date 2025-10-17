package com.example.ac2filmes.models;

public class Filme {
    private String id;

    private String titulo;

    private String diretor;

    private int dataLancamento;

    private int nota;

    private String genero;

    private boolean visto;

    public Filme() {}

    public Filme(String id, String titulo, String diretor, int dataLancamento, int nota, String genero, boolean visto) {
        this.id = id;
        this.titulo = titulo;
        this.diretor = diretor;
        this.dataLancamento = dataLancamento;
        this.nota = nota;
        this.genero = genero;
        this.visto = visto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDiretor() {
        return diretor;
    }

    public void setDiretor(String diretor) {
        this.diretor = diretor;
    }

    public int getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(int dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public int getNota() {
        return nota;
    }

    public void setNota(int nota) {
        this.nota = nota;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public boolean isVisto() {
        return visto;
    }

    public void setVisto(boolean visto) {
        this.visto = visto;
    }


}
