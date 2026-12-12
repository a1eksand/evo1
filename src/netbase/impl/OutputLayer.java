package netbase.impl;

import netbase.ActivationFunction;

public class OutputLayer extends NeuralLayer {

  public OutputLayer(int numberofneurons, ActivationFunction iaf, int numberofinputs, DoubleIterator doubleIterator) {
    super(numberofneurons, iaf);
    numberOfInputs = numberofinputs;
    nextLayer = null;
    init(doubleIterator);
  }

  @Override
  public void setNextLayer(NeuralLayer layer) {
    nextLayer = null;
  }

  @Override
  public void setPreviousLayer(NeuralLayer layer) {
    previousLayer = layer;
    if (layer.nextLayer != this) {
      layer.setNextLayer(this);
    }
  }

}
