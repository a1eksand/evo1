package netbase.impl;

import java.io.Serializable;
import netbase.ActivationFunction;

public class NeuralNet implements Serializable {

  private InputLayer inputLayer;
  private HiddenLayer[] hiddenLayer;
  private OutputLayer outputLayer;
  private int numberOfHiddenLayers;
  private int numberOfInputs;

  public NeuralNet(
      int numberofinputs, int numberofoutputs,
      int[] numberofhiddenneurons, ActivationFunction[] hiddenAcFnc,
      ActivationFunction outputAcFnc, DoubleIterator doubleIterator
  ) {
    numberOfHiddenLayers = numberofhiddenneurons.length;
    numberOfInputs = numberofinputs;
    if (numberOfHiddenLayers == hiddenAcFnc.length) {
      inputLayer = new InputLayer(numberofinputs, doubleIterator);
      if (numberOfHiddenLayers > 0) {
        hiddenLayer = new HiddenLayer[numberOfHiddenLayers];
      }
      for (int i = 0; i < numberOfHiddenLayers; i++) {
        if (i == 0) {
          hiddenLayer[i] = new HiddenLayer(numberofhiddenneurons[i], hiddenAcFnc[i], inputLayer.getNumberOfNeuronsInLayer(), doubleIterator);
          inputLayer.setNextLayer(hiddenLayer[i]);
        } else {
          hiddenLayer[i] = new HiddenLayer(numberofhiddenneurons[i], hiddenAcFnc[i], hiddenLayer[i - 1].getNumberOfNeuronsInLayer(), doubleIterator);
          hiddenLayer[i - 1].setNextLayer(hiddenLayer[i]);
        }
      }
      if (numberOfHiddenLayers > 0) {
        outputLayer = new OutputLayer(
            numberofoutputs,
            outputAcFnc,
            hiddenLayer[numberOfHiddenLayers - 1].getNumberOfNeuronsInLayer(),
            doubleIterator
        );
        hiddenLayer[numberOfHiddenLayers - 1].setNextLayer(outputLayer);
      } else {
        outputLayer = new OutputLayer(numberofinputs, outputAcFnc, numberofoutputs, doubleIterator);
        inputLayer.setNextLayer(outputLayer);
      }
    }
  }


  public double[] calc(double[] inputs) {
    assert this.numberOfInputs == inputs.length;
    inputLayer.setInputs(inputs);
    inputLayer.calc();
    if (numberOfHiddenLayers > 0) {
      for (int i = 0; i < numberOfHiddenLayers; i++) {
        HiddenLayer hl = hiddenLayer[i];
        hl.setInputs(hl.getPreviousLayer().getOutputs());
        hl.calc();
      }
    }
    outputLayer.setInputs(outputLayer.getPreviousLayer().getOutputs());
    outputLayer.calc();
    return outputLayer.getOutputs();
  }
}
