package com.ibm.wala.util.graph.labeled;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class SlowSparseNumberedLabeledGraphTest {
  @Test
  void duplicatePreservesTheDefaultLabel() {
    var graph = new SlowSparseNumberedLabeledGraph<String, String>("default");

    assertThat(SlowSparseNumberedLabeledGraph.duplicate(graph).getDefaultLabel())
        .isEqualTo("default");
  }

  @Test
  void duplicateRejectsAGraphWithoutADefaultLabel() {
    var graph = new SlowSparseNumberedLabeledGraph<String, String>();

    assertThatIllegalArgumentException()
        .isThrownBy(() -> SlowSparseNumberedLabeledGraph.duplicate(graph));
  }
}
