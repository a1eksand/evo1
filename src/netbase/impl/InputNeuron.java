package netbase.impl;

import netbase.Linear;

public class InputNeuron extends Neuron {

  public InputNeuron() {
    super(1, new Linear(1));
    bias = 0.0;
  }

  @Override
  public void init(DoubleIterator doubleIterator) {
    this.weight[0] = 1.0;
    this.weight[1] = 0.0;
  }

}
