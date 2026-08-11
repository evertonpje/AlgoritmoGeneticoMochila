package org.example;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Parâmetros do Teste
        int W = 3000;
        double taxaReproducao = 1.0;
        double taxaMutacao = 0.05;
        int tamanhoPopulacao = 10;
        int numeroGeracoes = 3;

        // Cadastro de Objetos (ID, PESO, LUCRO)
        List<Objeto> objetos = new ArrayList<>();
        objetos.add(new Objeto(1, 400, 200));
        objetos.add(new Objeto(2, 500, 200));
        objetos.add(new Objeto(3, 700, 300));
        objetos.add(new Objeto(4, 900, 400));
        objetos.add(new Objeto(5, 600, 100));
        objetos.add(new Objeto(6, 100, 100));
        objetos.add(new Objeto(7, 600, 5000));
        objetos.add(new Objeto(8, 1000, 300));

        // Execução do AG
        AlgoritmoGenetico ag = new AlgoritmoGenetico(
                tamanhoPopulacao,
                taxaReproducao,
                taxaMutacao,
                numeroGeracoes,
                W,
                objetos
        );

        Individuo melhorSolucao = ag.executar();

        // Resultado Final
        System.out.println(">>>> SOLUÇÃO ENCONTRADA <<<<");
        System.out.println(melhorSolucao);
        System.out.println("Lucro Total = R$" + melhorSolucao.getFitness());
        System.out.println("Peso Total = " + melhorSolucao.getPesoTotal() + "Kg");
    }
}