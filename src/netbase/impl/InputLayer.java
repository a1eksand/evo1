package netbase.impl;

import netbase.Linear;

public class InputLayer extends NeuralLayer {

  public InputLayer(int numberofinputs, DoubleIterator doubleIterator) {
    super(numberofinputs, new Linear(1));
    previousLayer = null;
    numberOfInputs = numberofinputs;
    init(doubleIterator);
  }

  @Override
  public void setNextLayer(NeuralLayer layer) {
    nextLayer = layer;
    if (layer.previousLayer != this) {
      layer.setPreviousLayer(this);
    }
  }

  @Override
  public void setPreviousLayer(NeuralLayer layer) {
    previousLayer = null;
  }

  @Override
  public void init(DoubleIterator doubleIterator) {
    for (int i = 0; i < numberOfInputs; i++) {
      neurons[i] = new InputNeuron();
      neurons[i].init(doubleIterator);
    }
  }

  @Override
  public void setInputs(double[] inputs) {
    assert this.numberOfInputs == inputs.length;
    this.inputs = inputs;
  }

  @Override
  public void calc() {
    for (int i = 0; i < numberOfNeuronsInLayer; i++) {
      double[] firstInput = {this.inputs[i]};
      outputs[i] = neurons[i].calc(firstInput);
    }
  }
}
