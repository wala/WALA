package com.ibm.wala.dataflow.graph;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.ibm.wala.fixpoint.BitVectorVariable;
import com.ibm.wala.util.intset.BitVector;
import org.junit.jupiter.api.Test;

class BitVectorMinusVectorTest {

  @Test
  void evaluateRejectsUnsetInputValue() {
    var operator = new BitVectorMinusVector(new BitVector());
    var output = new BitVectorVariable();
    var input = new BitVectorVariable();

    assertThatIllegalArgumentException()
        .isThrownBy(() -> operator.evaluate(output, input))
        .withMessage("S == null");
  }

  @Test
  void evaluateRemovesMaskedValuesFromInput() {
    var mask = new BitVector();
    mask.set(7);
    var operator = new BitVectorMinusVector(mask);
    var input = new BitVectorVariable();
    input.set(7);
    input.set(13);
    var output = new BitVectorVariable();

    operator.evaluate(output, input);

    assertThat(output.getValue()).containsExactly(13);
  }
}
