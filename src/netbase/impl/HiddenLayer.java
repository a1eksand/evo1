package netbase.impl;

import netbase.ActivationFunction;

public class HiddenLayer extends NeuralLayer {

  public HiddenLayer(
      int numberofneurons, ActivationFunction iaf,
      int numberofinputs, DoubleIterator doubleIterator
  ) {
    super(numberofneurons, iaf);
    numberOfInputs = numberofinputs;
    init(doubleIterator);
  }

  @Override
  public void setPreviousLayer(NeuralLayer previous) {
    this.previousLayer = previous;
    if (previous.nextLayer != this) {
      previous.setNextLayer(this);
    }
  }

  @Override
  public void setNextLayer(NeuralLayer next) {
    nextLayer = next;
    if (next.previousLayer != this) {
      next.setPreviousLayer(this);
    }
  }

}
