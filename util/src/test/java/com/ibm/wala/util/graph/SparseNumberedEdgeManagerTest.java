package com.ibm.wala.util.graph;

import static com.ibm.wala.util.graph.EdgeManagerAssert.assertThat;
import static com.ibm.wala.util.graph.EdgeManagerConditions.edge;
import static org.assertj.core.api.Assertions.allOf;
import static org.assertj.core.api.Assertions.not;

import com.ibm.wala.util.graph.impl.DelegatingNumberedNodeManager;
import com.ibm.wala.util.graph.impl.NodeWithNumber;
import com.ibm.wala.util.graph.impl.SparseNumberedEdgeManager;
import org.junit.jupiter.api.Test;

class SparseNumberedEdgeManagerTest {
  @Test
  void hasEdgeReturnsFalseForNullEndpoints() {
    var nodes = new DelegatingNumberedNodeManager<NodeWithNumber>();
    var source = new NodeWithNumber();
    var target = new NodeWithNumber();
    nodes.addNode(source);
    nodes.addNode(target);
    var edges = new SparseNumberedEdgeManager<>(nodes);
    edges.addEdge(source, target);

    assertThat(edges)
        .has(allOf(not(edge(null, target)), not(edge(source, null)), edge(source, target)));
  }
}
