package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetConditions.disjointFrom;
import static com.ibm.wala.util.intset.IntSetConditions.overlaps;
import static com.ibm.wala.util.intset.IntSetConditions.size;
import static com.ibm.wala.util.intset.SparseIntSetAssert.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SparseIntSetAssertTest {

  @Test
  void checksSparseContentsInOrder() {
    SparseIntSet set = SparseIntSet.pair(42, 99);

    assertThat(set).containsExactly(99, 42);
    assertThat(set).containsExactlyInOrder(42, 99);
    assertThatThrownBy(() -> assertThat(set).containsExactlyInOrder(99, 42))
        .isInstanceOf(AssertionError.class);
  }

  @Test
  void inheritsIntSetAssertionsAndRetainsSparseSpecificAssertions() {
    SparseIntSet set = SparseIntSet.pair(42, 99);

    assertThat(set)
        .isNotEmpty()
        .has(size(2))
        .contains(42)
        .containsAll(42, 99)
        .doesNotContain(100)
        .doesNotContainAny(100, 101)
        .is(overlaps(SparseIntSet.singleton(99)))
        .is(disjointFrom(SparseIntSet.singleton(100)))
        .containsExactlyInOrder(42, 99);
  }
}
