package rna;

import java.io.Serializable;

public class Neuron implements Serializable {
    private static final long serialVersionUID = 1L;

    private final double[] weights;
    private double bias;

    public Neuron(int inputSize) {
        weights = new double[inputSize];
        for (int i = 0; i < inputSize; i++) {
            weights[i] = Math.random() * 2 - 1;
        }
        bias = Math.random() * 2 - 1;
    }

    public Neuron(Neuron original, double mutationRate, double mutationAmount) {
        this.weights = original.weights.clone();
        this.bias = original.bias;

        for (int i = 0; i < weights.length; i++) {
            if (Math.random() < mutationRate) {
                weights[i] += (Math.random() * 2 - 1) * mutationAmount;
            }
        }

        if (Math.random() < mutationRate) {
            bias += (Math.random() * 2 - 1) * mutationAmount;
        }
    }

    public double forward(double[] inputs) {
        double sum = bias;
        for (int i = 0; i < weights.length; i++) {
            sum += weights[i] * inputs[i];
        }
        return sigmoid(sum);
    }

    public double[] getWeights() {
        return weights.clone();
    }

    private double sigmoid(double x) {
        return 1.0 / (1.0 + Math.exp(-x));
    }
}