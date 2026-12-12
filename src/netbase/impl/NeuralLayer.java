package netbase.impl;

import java.io.Serializable;
import netbase.ActivationFunction;

public abstract class NeuralLayer implements Serializable {

  protected int numberOfNeuronsInLayer;
  protected ActivationFunction activationFnc;
  protected NeuralLayer previousLayer;
  protected NeuralLayer nextLayer;
  protected double[] inputs;
  protected double[] outputs;
  protected int numberOfInputs;
  protected Neuron[] neurons;

  public NeuralLayer(int numberofneurons, ActivationFunction iaf) {
    this.numberOfNeuronsInLayer = numberofneurons;
    this.activationFnc = iaf;
    neurons = new Neuron[numberofneurons];
    outputs = new double[numberofneurons];
  }

  public int getNumberOfNeuronsInLayer() {
    return numberOfNeuronsInLayer;
  }

  public Neuron[] getNeurons() {
    return neurons;
  }

  protected NeuralLayer getPreviousLayer() {
    return previousLayer;
  }

  protected void setPreviousLayer(NeuralLayer layer) {
    previousLayer = layer;
  }

  protected NeuralLayer getNextLayer() {
    return nextLayer;
  }

  protected void setNextLayer(NeuralLayer layer) {
    nextLayer = layer;
  }

  protected void init(DoubleIterator doubleIterator) {
    if (numberOfNeuronsInLayer >= 0) {
      for (int i = 0; i < numberOfNeuronsInLayer; i++) {
        var neuron = new Neuron(numberOfInputs, activationFnc);
        neuron.init(doubleIterator);
        neurons[i] = neuron;
      }
    }
  }

  protected void setInputs(double[] inputs) {
    assert this.numberOfInputs == inputs.length;
    this.inputs = inputs;
  }

  protected void calc() {
    for (int i = 0; i < numberOfNeuronsInLayer; i++) {
      outputs[i] = neurons[i].calc(this.inputs);
    }
  }

  protected double[] getOutputs() {
    return outputs;
  }
}
