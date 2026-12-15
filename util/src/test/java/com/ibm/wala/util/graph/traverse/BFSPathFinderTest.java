package com.ibm.wala.util.graph.traverse;

import static org.assertj.core.api.Assertions.assertThat;

import com.ibm.wala.util.graph.impl.SlowSparseNumberedGraph;
import org.junit.jupiter.api.Test;

class BFSPathFinderTest {
  @Test
  void findsPathBackToTheRoot() {
    var graph = SlowSparseNumberedGraph.<String>make();
    graph.addNode("root");
    graph.addNode("middle");
    graph.addNode("target");
    graph.addEdge("root", "middle");
    graph.addEdge("middle", "target");

    var finder = new BFSPathFinder<>(graph, "root", "target");

    assertThat(finder.find()).containsExactly("target", "middle", "root");
  }
}
