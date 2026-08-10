package org.example;


import java.util.Arrays;
import java.util.List;

public class Individuo implements Comparable<Individuo> {
    private int[] genes;
    private int fitness;
    private int pesoTotal;
    private double probabilidade;
    private String idNome;

    public Individuo(int numGenes) {
        this.genes = new int[numGenes];
        this.idNome = "X_0,0";
    }

    public void inicializarAleatorio() {
        for (int i = 0; i < genes.length; i++) {
            this.genes[i] = Math.random() < 0.5 ? 0 : 1;
        }
    }

    public void calcularFitnessEPeso(List<Objeto> objetos, int capacidadeMaxima) {
        int tempPeso = 0;
        int tempLucro = 0;

        for (int i = 0; i < genes.length; i++) {
            if (genes[i] == 1) {
                tempPeso += objetos.get(i).getPeso();
                tempLucro += objetos.get(i).getLucro();
            }
        }

        this.pesoTotal = tempPeso;

        // Se ultrapassar a capacidade da mochila, o fitness é zerado
        if (this.pesoTotal > capacidadeMaxima) {
            this.fitness = 0;
        } else {
            this.fitness = tempLucro;
        }
    }

    public int[] getGenes() { return genes; }
    public void setGenes(int[] genes) { this.genes = genes.clone(); }

    public int getFitness() { return fitness; }
    public int getPesoTotal() { return pesoTotal; }

    public double getProbabilidade() { return probabilidade; }
    public void setProbabilidade(double probabilidade) { this.probabilidade = probabilidade; }

    public String getIdNome() { return idNome; }
    public void setIdNome(String idNome) { this.idNome = idNome; }

    @Override
    public Individuo clone() {
        Individuo novo = new Individuo(this.genes.length);
        novo.setGenes(this.genes);
        novo.fitness = this.fitness;
        novo.pesoTotal = this.pesoTotal;
        novo.probabilidade = this.probabilidade;
        novo.idNome = this.idNome;
        return novo;
    }

    // Ordenação decrescente por Fitness
    @Override
    public int compareTo(Individuo outro) {
        return Integer.compare(outro.fitness, this.fitness);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("INDIVÍDUO SOLUÇÃO: ").append(idNome).append(": ");
        sb.append(Arrays.toString(genes)).append(" / Fit:").append((double) fitness);
        sb.append(" / Prob:").append(probabilidade);
        return sb.toString();
    }
}