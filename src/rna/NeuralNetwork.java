package rna;

import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class NeuralNetwork {
    private final byte numInputs;
    private final List<Neuron> hiddenLayer;
    private final Neuron outputNeuron;
    private final double[] hiddenOutputs;

    public NeuralNetwork(byte numInputs, byte numHidden) {
        this.numInputs = numInputs;

        hiddenLayer = new ArrayList<>();
        for (int i = 0; i < numHidden; i++) {
            hiddenLayer.add(new Neuron(numInputs));
        }

        outputNeuron = new Neuron(numHidden);
        hiddenOutputs = new double[numHidden];
    }

    public NeuralNetwork(NeuralNetwork original, double mutationRate, double mutationAmount) {
        this.numInputs = original.numInputs;

        hiddenLayer = new ArrayList<>();
        for (Neuron neuron : original.hiddenLayer) {
            hiddenLayer.add(new Neuron(neuron, mutationRate, mutationAmount));
        }

        outputNeuron = new Neuron(original.outputNeuron, mutationRate, mutationAmount);
        hiddenOutputs = new double[hiddenLayer.size()];
    }

    public boolean predict(double[] inputs) {
        if (inputs.length != numInputs) {
            throw new IllegalArgumentException(
                    "The input array length (" + inputs.length + ") does not match numInputs (" + numInputs + ")"
            );
        }

        for (int i = 0; i < hiddenLayer.size(); i++) {
            hiddenOutputs[i] = hiddenLayer.get(i).forward(inputs);
        }

        return outputNeuron.forward(hiddenOutputs) > 0.5;
    }
}