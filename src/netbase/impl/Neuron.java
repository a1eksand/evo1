package netbase.impl;

import java.io.Serializable;
import netbase.ActivationFunction;


public class Neuron implements Serializable {

  protected double[] weight;
  protected double bias = 1.0;
  private int numberOfInputs;
  private ActivationFunction activationFunction;

  public Neuron(int numberofinputs, ActivationFunction iaf) {
    numberOfInputs = numberofinputs;
    weight = new double[numberofinputs + 1];
    activationFunction = iaf;
  }

  public void init(DoubleIterator doubleIterator) {
    if (numberOfInputs > 0) {
      for (int i = 0; i <= numberOfInputs; i++) {
        this.weight[i] = doubleIterator.nextDouble();
      }
    }
  }

  public double calc(double[] inputs) {
    double outputBeforeActivation = 0.0;
    for (int i = 0; i <= numberOfInputs; i++) {
      outputBeforeActivation += (i == numberOfInputs ? bias : inputs[i]) * weight[i];
    }
    return activationFunction.calc(outputBeforeActivation);
  }
}
