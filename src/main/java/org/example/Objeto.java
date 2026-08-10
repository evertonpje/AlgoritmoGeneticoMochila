package org.example;

public class Objeto {
    private int id;
    private int peso;
    private int lucro;

    public Objeto(int id, int peso, int lucro) {
        this.id = id;
        this.peso = peso;
        this.lucro = lucro;
    }

    public int getId() { return id; }
    public int getPeso() { return peso; }
    public int getLucro() { return lucro; }
}
