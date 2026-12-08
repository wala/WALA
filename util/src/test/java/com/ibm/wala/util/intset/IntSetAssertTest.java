package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static com.ibm.wala.util.intset.IntSetConditions.disjointFrom;
import static com.ibm.wala.util.intset.IntSetConditions.overlaps;
import static com.ibm.wala.util.intset.IntSetConditions.size;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class IntSetAssertTest {

  @Test
  void testsIntSetAssertMethodsAndConditions() {
    MutableSparseIntSet set = MutableSparseIntSet.makeEmpty();
    assertThat(set).isEmpty();

    set.add(42);
    set.add(99);

    assertThat(set)
        .isNotEmpty()
        .has(size(2))
        .contains(42)
        .contains(99)
        .doesNotContain(100)
        .containsAll(42, 99)
        .doesNotContainAny(100, 101)
        .containsExactly(42, 99)
        .containsExactlyInOrder(42, 99);

    assertThat(set).containsExactly(99, 42);
  }

  @Test
  void checksSetOverlapAndDisjointness() {
    IntSet set = SparseIntSet.pair(42, 99);

    assertThat(set)
        .is(overlaps(SparseIntSet.singleton(99)))
        .is(disjointFrom(SparseIntSet.singleton(100)));
  }

  @Test
  void rejectsIncorrectBulkMembershipAndOverlapExpectations() {
    IntSet set = SparseIntSet.pair(42, 99);

    assertThatThrownBy(() -> assertThat(set).containsAll(42, 100))
        .isInstanceOf(AssertionError.class);
    assertThatThrownBy(() -> assertThat(set).doesNotContainAny(99, 100))
        .isInstanceOf(AssertionError.class);
    assertThatThrownBy(() -> assertThat(set).is(overlaps(SparseIntSet.singleton(100))))
        .isInstanceOf(AssertionError.class);
    assertThatThrownBy(() -> assertThat(set).is(disjointFrom(SparseIntSet.singleton(99))))
        .isInstanceOf(AssertionError.class);
  }

  @Test
  void orderedContentsRespectIterationOrder() {
    IntSet set = SparseIntSet.pair(42, 99);

    assertThatThrownBy(() -> assertThat(set).containsExactlyInOrder(99, 42))
        .isInstanceOf(AssertionError.class);
  }

  @Test
  void rejectsNullIntSet() {
    assertThatThrownBy(() -> assertThat(null).isNotNull()).isInstanceOf(AssertionError.class);
  }
}
