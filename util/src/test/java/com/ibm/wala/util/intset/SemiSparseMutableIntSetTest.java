package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.IntSetAssert.assertThat;
import static com.ibm.wala.util.intset.PrimitiveIteratorAssertions.assertExhausted;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class SemiSparseMutableIntSetTest {

  @Test
  void emptyIteratorThrowsOnExhaustion() {
    assertExhausted(new SemiSparseMutableIntSet().intIterator());
  }

  @Test
  void sparseIteratorThrowsAfterLastElement() {
    SemiSparseMutableIntSet set = new SemiSparseMutableIntSet();
    set.add(7);
    IntIterator iterator = set.intIterator();

    assertThat(iterator.next()).isEqualTo(7);
    assertExhausted(iterator);
  }

  @Test
  void denseIteratorThrowsOnRepeatedCallsAfterExhaustion() {
    SemiSparseMutableIntSet set = denseSet();
    IntIterator iterator = set.intIterator();

    assertThat(toList(iterator))
        .containsExactlyElementsOf(IntStream.range(0, 1000).boxed().toList());
    assertExhausted(iterator);
    assertThatThrownBy(iterator::next).isInstanceOf(NoSuchElementException.class);
  }

  @Test
  void mixedIteratorThrowsAfterSparseAndDenseValues() {
    SemiSparseMutableIntSet set = denseSet();
    set.add(1000000);
    IntIterator iterator = set.intIterator();

    assertThat(toList(iterator))
        .containsExactlyInAnyOrderElementsOf(
            IntStream.concat(IntStream.range(0, 1000), IntStream.of(1000000)).boxed().toList());
    assertExhausted(iterator);
  }

  @Test
  void findsMembersInSparseOnlySet() {
    var set = new SemiSparseMutableIntSet();
    set.add(7);

    // IntSetAssert.containsExactly uses foreach. Check contains(int) for sparse-only lookup.
    assertThat(set).contains(7).doesNotContain(8);
  }

  @Test
  void findsMembersInBothDenseAndSparseRanges() {
    var set = denseSet();
    set.remove(500);
    set.add(1_000_000);

    // Exercise contains(int) for a dense member, a sparse member, and a hole in the dense range.
    assertThat(set).contains(499).contains(1_000_000).doesNotContain(500);
  }

  @Test
  void iteratesSparseValuesAfterDenseRangeIsEmptied() {
    var set = denseSet();
    set.add(1_000_000);
    set.intersectWith(SparseIntSet.singleton(1_000_000));

    var iterator = set.intIterator();

    assertThat(iterator.next()).isEqualTo(1_000_000);
    assertExhausted(iterator);
  }

  @Test
  void unionWithDenseOperandPreservesSparseValuesInsideAndOutsideItsRange() {
    var set = new SemiSparseMutableIntSet();
    set.add(500);
    set.add(1_000_000);
    var other = denseSet();
    other.remove(500);

    // addAll reports that the union grew the set. The unordered list comparison keeps
    // duplicate iterator values visible when a sparse value moves into the dense range.
    assertThat(set.addAll(other)).as("union adds dense values").isTrue();
    assertThat(toList(set.intIterator()))
        .containsExactlyInAnyOrderElementsOf(
            IntStream.concat(IntStream.range(0, 1000), IntStream.of(1_000_000)).boxed().toList());
  }

  @Test
  void unionOfDenseOperandsPreservesSparseValuesInsideAndOutsideMergedRange() {
    var set = denseSet();
    set.remove(500);
    var other = denseSetStartingAt(10_000);
    other.add(500);
    other.add(1_000_000);

    // The union grows the set and fills the hole at 500 with the operand's sparse value.
    // Compare all iterator values to catch loss or duplication when the ranges merge.
    assertThat(set.addAll(other)).as("union adds dense and sparse values").isTrue();
    assertThat(toList(set.intIterator()))
        .containsExactlyInAnyOrderElementsOf(
            IntStream.concat(
                    IntStream.concat(IntStream.range(0, 1000), IntStream.range(10_000, 11_000)),
                    IntStream.of(1_000_000))
                .boxed()
                .toList());
  }

  private static SemiSparseMutableIntSet denseSet() {
    return denseSetStartingAt(0);
  }

  private static SemiSparseMutableIntSet denseSetStartingAt(int firstValue) {
    SemiSparseMutableIntSet set = new SemiSparseMutableIntSet();
    for (int i = firstValue; i < firstValue + 1000; i++) {
      set.add(i);
    }
    return set;
  }

  private static List<Integer> toList(IntIterator iterator) {
    List<Integer> result = new ArrayList<>();
    while (iterator.hasNext()) {
      result.add(iterator.next());
    }
    return result;
  }
}
