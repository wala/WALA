package com.ibm.wala.dataflow.graph;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.ibm.wala.fixpoint.BitVectorVariable;
import com.ibm.wala.util.intset.BitVector;
import org.junit.jupiter.api.Test;

class BitVectorFilterTest {

  @Test
  void evaluateAddsUnmaskedInputBitsToDestination() {
    var mask = new BitVector();
    mask.set(4);
    var filter = new BitVectorFilter(mask);
    var input = new BitVectorVariable();
    input.set(4);
    input.set(7);
    var destination = new BitVectorVariable();
    destination.set(1);

    filter.evaluate(destination, input);

    assertThat(destination.getValue()).containsExactly(1, 7);
  }

  @Test
  void evaluateRejectsNullDestination() {
    var filter = new BitVectorFilter(new BitVector());
    var input = new BitVectorVariable();

    assertThatIllegalArgumentException()
        .isThrownBy(() -> filter.evaluate(null, input))
        .withMessage("null other");
  }

  @Test
  void evaluateRejectsNullInput() {
    var filter = new BitVectorFilter(new BitVector());
    var destination = new BitVectorVariable();

    assertThatIllegalArgumentException()
        .isThrownBy(() -> filter.evaluate(destination, (BitVectorVariable) null))
        .withMessage("rhs == null");
  }
}
