package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class AlgoritmoGenetico {
    private int tamanhoPopulacao;
    private double taxaCrossover;
    private double taxaMutacao;
    private int numGeracoes;
    private int capacidadeMochila;
    private List<Objeto> objetos;
    private Random random;

    public AlgoritmoGenetico(int tamanhoPopulacao, double taxaCrossover, double taxaMutacao,
                             int numGeracoes, int capacidadeMochila, List<Objeto> objetos) {
        this.tamanhoPopulacao = tamanhoPopulacao;
        this.taxaCrossover = taxaCrossover;
        this.taxaMutacao = taxaMutacao;
        this.numGeracoes = numGeracoes;
        this.capacidadeMochila = capacidadeMochila;
        this.objetos = objetos;
        this.random = new Random();
    }

    public Individuo executar() {
        List<Individuo> populacao = inicializarPopulacao();
        avaliarEAtualizarProbabilidades(populacao);
        Collections.sort(populacao);

        // Exibe a tabela da População Inicial (1ª Geração)
        imprimirTabelaGeracao(populacao, 1);

        // Executa exatamente até completar o total de gerações configurado no Main (ex: 3)
        for (int g = 2; g <= numGeracoes; g++) {
            List<Individuo> novaPopulacao = new ArrayList<>();

            // Processo de Reprodução (Crossover)
            while (novaPopulacao.size() < tamanhoPopulacao) {
                Individuo pai1 = selecionarPorRoleta(populacao).clone();
                Individuo pai2 = selecionarPorRoleta(populacao).clone();

                int tentativas = 0;
                while (pai1.getIdNome().equals(pai2.getIdNome()) && tentativas < 10) {
                    pai2 = selecionarPorRoleta(populacao).clone();
                    tentativas++;
                }

                Individuo filho1, filho2;

                if (random.nextDouble() < taxaCrossover) {
                    Individuo[] filhos = crossover(pai1, pai2);
                    filho1 = filhos[0];
                    filho2 = filhos[1];
                } else {
                    filho1 = pai1.clone();
                    filho2 = pai2.clone();
                }

                // Aplicação da Mutação
                mutar(filho1);
                mutar(filho2);

                novaPopulacao.add(filho1);
                if (novaPopulacao.size() < tamanhoPopulacao) {
                    novaPopulacao.add(filho2);
                }
            }

            // Nomeia os novos indivíduos com o número da geração atual (g)
            for (int i = 0; i < novaPopulacao.size(); i++) {
                novaPopulacao.get(i).setIdNome("X_" + (i + 1) + "," + g);
            }

            avaliarEAtualizarProbabilidades(novaPopulacao);

            // Ajuste Populacional: união de pais e filhos para seleção natural
            List<Individuo> populacaoUnida = new ArrayList<>();
            for (Individuo ind : populacao) {
                populacaoUnida.add(ind.clone());
            }
            for (Individuo ind : novaPopulacao) {
                populacaoUnida.add(ind.clone());
            }

            avaliarEAtualizarProbabilidades(populacaoUnida);
            Collections.sort(populacaoUnida);

            populacao = new ArrayList<>(populacaoUnida.subList(0, tamanhoPopulacao));
            avaliarEAtualizarProbabilidades(populacao);

            // Imprime a tabela da geração corrente (g)
            imprimirTabelaGeracao(populacao, g);
        }

        return populacao.get(0);
    }

    private List<Individuo> inicializarPopulacao() {
        List<Individuo> pop = new ArrayList<>();
        for (int i = 0; i < tamanhoPopulacao; i++) {
            Individuo ind = new Individuo(objetos.size());
            ind.inicializarAleatorio();
            // Define o identificador inicial como Geração 1 (ex: X_1,1)
            ind.setIdNome("X_" + (i + 1) + ",1");
            pop.add(ind);
        }
        return pop;
    }

    private void avaliarEAtualizarProbabilidades(List<Individuo> pop) {
        double fitnessTotal = 0;

        for (Individuo ind : pop) {
            ind.calcularFitnessEPeso(objetos, capacidadeMochila);
            fitnessTotal += ind.getFitness();
        }

        for (Individuo ind : pop) {
            if (fitnessTotal > 0) {
                ind.setProbabilidade(ind.getFitness() / fitnessTotal);
            } else {
                ind.setProbabilidade(0.0);
            }
        }
    }

    private Individuo selecionarPorRoleta(List<Individuo> pop) {
        double r = random.nextDouble();
        double acumulado = 0.0;

        for (Individuo ind : pop) {
            acumulado += ind.getProbabilidade();
            if (r <= acumulado) {
                return ind;
            }
        }
        return pop.get(pop.size() - 1);
    }

    private Individuo[] crossover(Individuo p1, Individuo p2) {
        int ponto = random.nextInt(objetos.size() - 1) + 1;
        Individuo f1 = new Individuo(objetos.size());
        Individuo f2 = new Individuo(objetos.size());

        for (int i = 0; i < objetos.size(); i++) {
            if (i < ponto) {
                f1.getGenes()[i] = p1.getGenes()[i];
                f2.getGenes()[i] = p2.getGenes()[i];
            } else {
                f1.getGenes()[i] = p2.getGenes()[i];
                f2.getGenes()[i] = p1.getGenes()[i];
            }
        }
        return new Individuo[]{f1, f2};
    }

    private void mutar(Individuo ind) {
        for (int i = 0; i < ind.getGenes().length; i++) {
            if (random.nextDouble() < taxaMutacao) {
                ind.getGenes()[i] = ind.getGenes()[i] == 0 ? 1 : 0;
            }
        }
    }

    private void imprimirTabelaGeracao(List<Individuo> pop, int geracao) {
        System.out.println("\n=========================================================================");
        System.out.println("                     TABELA DA " + geracao + "ª GERAÇÃO");
        System.out.println("=========================================================================");
        System.out.printf("%-10s | %-24s | %-8s | %-8s | %-12s%n",
                "Cromossomo", "Genes (Vetor)", "Fitness", "Peso", "Probabilidade");
        System.out.println("-------------------------------------------------------------------------");

        int fitnessTotal = 0;
        int pesoTotal = 0;

        for (Individuo ind : pop) {
            System.out.printf("%-10s | %-24s | %-8d | %-8d | %-12.8f%n",
                    ind.getIdNome(),
                    Arrays.toString(ind.getGenes()),
                    ind.getFitness(),
                    ind.getPesoTotal(),
                    ind.getProbabilidade());

            fitnessTotal += ind.getFitness();
            pesoTotal += ind.getPesoTotal();
        }

        System.out.println("-------------------------------------------------------------------------");
        System.out.printf("%-10s | %-24s | %-8d | %-8d | %-12s%n",
                "TOTAL", "", fitnessTotal, pesoTotal, "1.00000000");
        System.out.println("=========================================================================\n");
    }
}