package com.ibm.wala.util.graph.traverse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.junit.jupiter.api.DynamicContainer.dynamicContainer;
import static org.junit.jupiter.api.DynamicTest.dynamicTest;

import com.ibm.wala.util.graph.NumberedGraph;
import com.ibm.wala.util.graph.impl.SlowSparseNumberedGraph;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import org.junit.jupiter.api.DynamicContainer;
import org.junit.jupiter.api.TestFactory;

class TraversalIteratorTest {
  @TestFactory
  List<DynamicContainer> constructorsTakingOnlyAGraph() {
    return List.of(
        graphConstructor("BFSIterator", BFSIterator::new, "node"),
        graphConstructor(
            "NumberedDFSDiscoverTimeIterator", NumberedDFSDiscoverTimeIterator::new, "node"),
        graphConstructor("SCCIterator", SCCIterator::new, Set.of("node")),
        graphConstructor("SlowDFSFinishTimeIterator", SlowDFSFinishTimeIterator::new, "node"));
  }

  private static DynamicContainer graphConstructor(
      String name, Function<NumberedGraph<String>, Iterator<?>> construct, Object expected) {
    return dynamicContainer(
        name,
        List.of(
            dynamicTest(
                "rejects a null graph",
                () -> assertThatIllegalArgumentException().isThrownBy(() -> construct.apply(null))),
            dynamicTest(
                "traverses a singleton graph",
                () -> {
                  var graph = SlowSparseNumberedGraph.<String>make();
                  graph.addNode("node");

                  assertThat(construct.apply(graph))
                      .toIterable()
                      .singleElement()
                      .isEqualTo(expected);
                })));
  }
}
