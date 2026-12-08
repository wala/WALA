package com.ibm.wala.util.intset;

import static com.ibm.wala.util.intset.LongSetConditions.subsetOf;
import static com.ibm.wala.util.intset.PrimitiveIteratorAssertions.assertExhausted;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SparseLongSetTest {

  @Test
  void copiesEmptySetWithoutBackingArray() {
    LongSet empty = new SparseLongSet();

    assertThat(new SparseLongSet(empty).size()).isZero();
  }

  @Test
  void copiesPopulatedSetWithoutSharingItsStorage() {
    var source = new MutableSparseLongSet(new long[] {7, 1L << 34});
    var copy = new SparseLongSet(source);

    source.remove(7);

    assertThat(values(copy)).containsExactly(7L, 1L << 34);
  }

  @Test
  void copiesSignedValuesFromIntSet() {
    var copy = new SparseLongSet(SparseIntSet.pair(-7, 13));

    assertThat(values(copy)).containsExactly(-7L, 13L);
  }

  @Test
  void allocatedEmptySetIsSubsetOfEmptySetWithoutBackingArray() {
    var empty = MutableSparseLongSet.createMutableSparseLongSet(4);

    LongSetAssert.assertThat(empty).is(subsetOf(new SparseLongSet()));
  }

  @Test
  void nonemptySetIsNotSubsetOfAllocatedEmptySet() {
    var empty = MutableSparseLongSet.createMutableSparseLongSet(4);

    LongSetAssert.assertThat(SparseLongSet.singleton(7)).isNot(subsetOf(empty));
  }

  @Test
  void addingAfterLastValueIgnoresSpareCapacity() {
    var set = MutableSparseLongSet.createMutableSparseLongSet(4);
    set.add(7);

    assertThat(values(SparseLongSet.add(set, 13))).containsExactly(7L, 13L);
  }

  @Test
  void addingToAllocatedEmptySetIgnoresUnusedSlots() {
    var set = MutableSparseLongSet.createMutableSparseLongSet(4);

    assertThat(values(SparseLongSet.add(set, 13))).containsExactly(13L);
  }

  @Test
  void addingToNullSourceCreatesSingleton() {
    assertThat(values(SparseLongSet.add(null, 13))).containsExactly(13L);
  }

  @Test
  void addingBetweenValuesPreservesSortedOrder() {
    var set = SparseLongSet.pair(7, 13);

    assertThat(values(SparseLongSet.add(set, 9))).containsExactly(7L, 9L, 13L);
  }

  @Test
  void addingAnExistingValuePreservesSetContents() {
    var set = SparseLongSet.pair(7, 13);

    assertThat(values(SparseLongSet.add(set, 7))).containsExactly(7L, 13L);
  }

  @Test
  void elementAtReadsLongValueFromNonemptySet() {
    assertThat(SparseLongSet.pair(7, 1L << 34).elementAt(1)).isEqualTo(1L << 34);
  }

  @Test
  void emptySetWithoutBackingArrayVisitsNoValues() {
    assertThat(values(new SparseLongSet())).isEmpty();
  }

  @Test
  void foreachExcludingVisitsOnlyValuesOutsideFilter() {
    var visited = new ArrayList<Long>();

    SparseLongSet.pair(7, 1L << 34).foreachExcluding(SparseLongSet.singleton(7), visited::add);

    assertThat(visited).containsExactly(1L << 34);
  }

  @Test
  void foreachExcludingVisitsNoValuesWithoutBackingArray() {
    var visited = new ArrayList<Long>();

    new SparseLongSet().foreachExcluding(SparseLongSet.singleton(7), visited::add);

    assertThat(visited).isEmpty();
  }

  @Test
  void sparseSetsOverlapOnlyWhenBothContainTheSameValue() {
    var empty = new SparseLongSet();
    var pair = SparseLongSet.pair(7, 13);
    var singleton = SparseLongSet.singleton(13);

    assertSoftly(softly -> {
      softly.assertThat(pair.containsAny(singleton)).as("%s overlaps %s", pair, singleton).isTrue();
      softly.assertThat(empty.containsAny(pair)).as("empty receiver overlaps %s", pair).isFalse();
      softly.assertThat(pair.containsAny(empty)).as("%s overlaps empty operand", pair).isFalse();
    });
  }

  @Test
  void intersectingSingletonWithDisjointSetEmptiesReceiver() {
    var set = new MutableSparseLongSet(new long[] {7});

    set.intersectWith(SparseLongSet.pair(9, 13));

    assertThat(values(set)).isEmpty();
  }

  @Test
  void intersectingSingletonWithContainingSetKeepsItsValue() {
    var set = new MutableSparseLongSet(new long[] {7});

    set.intersectWith(SparseLongSet.pair(7, 13));

    assertThat(values(set)).containsExactly(7L);
  }

  @Test
  void intersectingLargerSetWithIncludedSingletonKeepsCommonValue() {
    var set = new MutableSparseLongSet(new long[] {7, 9, 13});

    set.intersectWith(SparseLongSet.singleton(9));

    assertThat(values(set)).containsExactly(9L);
  }

  @Test
  void intersectingWithAbsentSingletonEmptiesReceiver() {
    var set = new MutableSparseLongSet(new long[] {7, 13});

    set.intersectWith(SparseLongSet.singleton(9));

    assertThat(values(set)).isEmpty();
  }

  @Test
  void emptyIteratorThrowsOnExhaustion() {
    assertExhausted(new SparseLongSet().longIterator());
  }

  @Test
  void iteratorThrowsAfterLastElement() {
    LongIterator iterator = new SparseLongSet(new long[] {7}).longIterator();

    assertThat(iterator.next()).isEqualTo(7);
    assertExhausted(iterator);
  }

  @Test
  void iteratorStopsBeforeUnusedCapacity() {
    MutableSparseLongSet set = MutableSparseLongSet.createMutableSparseLongSet(4);
    set.add(7);
    LongIterator iterator = set.longIterator();

    assertThat(iterator.next()).isEqualTo(7);
    assertExhausted(iterator);
  }

  private static List<Long> values(LongSet set) {
    var values = new ArrayList<Long>();
    set.foreach(values::add);
    return values;
  }
}
