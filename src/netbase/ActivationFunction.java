package netbase;

import java.io.Serializable;
import java.util.List;
import java.util.function.Function;

public interface ActivationFunction extends Serializable {

  List<Function<Double, ? extends ActivationFunction>> functionFactories = List.of(HyperTan::new, Linear::new, Sigmoid::new, Step::new);

  
  double calc(double x);
}
