/*
 * Copyright (c) 2002 - 2006 IBM Corporation.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 */
package com.ibm.wala.util.intset;

import static com.google.common.base.Preconditions.checkArgument;
import static com.ibm.wala.util.nullability.NullabilityUtil.castToNonNull;

import com.ibm.wala.util.debug.Assertions;
import com.ibm.wala.util.debug.UnimplementedError;
import java.util.NoSuchElementException;
import java.util.StringTokenizer;
import java.util.TreeSet;
import org.jspecify.annotations.Nullable;

/** A sparse ordered, duplicate-free, fully-encapsulated set of longs; not necessary mutable */
public class SparseLongSet implements LongSet {

  private static final int SINGLETON_CACHE_SIZE = 0;

  private static final SparseLongSet[] singletonCache = new SparseLongSet[SINGLETON_CACHE_SIZE];

  static {
    for (int i = 0; i < SINGLETON_CACHE_SIZE; i++) {
      singletonCache[i] = new SparseLongSet(new long[] {i});
    }
  }

  // TODO: I'm not thrilled with exposing these to subclasses, but
  // it seems expedient for now.
  /** The backing array. A null array implies an empty set. An empty set can retain its array. */
  protected long @Nullable [] elements;

  /** The number of entries in the backing store that are valid. */
  protected int size = 0;

  /////////////////////////////////////////////////////////////////////////////
  //
  //  Constructors & Factories
  //
  /////////////////////////////////////////////////////////////////////////////

  protected SparseLongSet(int size) {
    elements = new long[size];
    this.size = size;
  }

  /**
   * Subclasses should use this with extreme care. Do not allow the backing array to escape
   * elsewhere.
   */
  protected SparseLongSet(long[] backingArray) {
    checkArgument(backingArray != null, "backingArray is null");
    elements = backingArray;
    this.size = backingArray.length;
  }

  /** Subclasses should use this with extreme care. */
  public SparseLongSet() {
    elements = null;
    this.size = 0;
  }

  protected SparseLongSet(SparseLongSet S) {
    cloneState(S);
  }

  private void cloneState(SparseLongSet S) {
    long[] source = S.elements;
    elements = source == null ? null : source.clone();
    this.size = S.size;
  }

  public SparseLongSet(IntSet S) throws IllegalArgumentException {
    checkArgument(S != null, "S == null");
    long[] newElements = new long[S.size()];
    S.foreach(
        new IntSetAction() {
          private int index = 0;

          @Override
          public void act(int i) {
            newElements[index++] = i;
          }
        });
    elements = newElements;
    size = newElements.length;
  }

  public SparseLongSet(LongSet S) throws IllegalArgumentException {
    checkArgument(S != null, "S == null");
    if (S instanceof SparseLongSet sparseLongSet) {
      cloneState(sparseLongSet);
    } else {
      long[] newElements = new long[S.size()];
      S.foreach(
          new LongSetAction() {
            private int index = 0;

            @Override
            public void act(long i) {
              newElements[index++] = i;
            }
          });
      elements = newElements;
      size = newElements.length;
    }
  }

  /** Does this set contain value x? */
  @Override
  public final boolean contains(long x) {
    if (elements == null) {
      return false;
    }
    return LongSetUtil.binarySearch(elements, x, 0, size - 1) >= 0;
  }

  /**
   * @return index i s.t. elements[i] == x, or -1 if not found.
   */
  public final int getIndex(long x) {
    if (elements == null) {
      return -1;
    }
    return LongSetUtil.binarySearch(elements, x, 0, size - 1);
  }

  @Override
  public final int size() {
    return size;
  }

  @Override
  public final boolean isEmpty() {
    return size == 0;
  }

  public final long elementAt(int idx) throws NoSuchElementException {
    if (idx < 0 || idx >= size) {
      throw new NoSuchElementException();
    }
    return castToNonNull(elements)[idx];
  }

  private boolean sameValueInternal(SparseLongSet that) {
    if (size != that.size) {
      return false;
    }
    if (size == 0) {
      return true;
    }
    long[] left = castToNonNull(elements);
    long[] right = castToNonNull(that.elements);
    for (int i = 0; i < size; i++) {
      if (left[i] != right[i]) {
        return false;
      }
    }
    return true;
  }

  @Override
  public boolean sameValue(LongSet that) throws IllegalArgumentException, UnimplementedError {
    checkArgument(that != null, "that == null");
    if (that instanceof SparseLongSet sparseLongSet) {
      return sameValueInternal(sparseLongSet);
    } else {
      return Assertions.UNREACHABLE(that.getClass().toString());
    }
  }

  /**
   * @return true iff {@code this} is a subset of {@code that}.
   *     <p>Faster than: {@code this.diff(that) == EMPTY}.
   */
  private boolean isSubsetInternal(SparseLongSet that) {

    if (isEmpty()) return true;
    if (that.isEmpty()) return false;
    if (this.equals(that)) return true;
    if (this.sameValue(that)) {
      return true;
    }

    long[] ar = castToNonNull(elements);
    int ai = 0;
    int al = size;
    long[] br = castToNonNull(that.elements);
    int bi = 0;
    int bl = that.size;

    while (ai < al && bi < bl) {
      long cmp = (ar[ai] - br[bi]);
      // (fail when element only found in 'a')
      if (cmp > 0) { // a greater
        bi++;
      } else if (cmp < 0) { // b greater
        return false;
      } else {
        ai++;
        bi++;
      }
    }
    if (bi == bl && ai < al) {
      // we ran off the end of b without finding an a
      return false;
    }

    return true;
  }

  /**
   * Compute the asymmetric difference of two sets, a \ b.
   *
   * @throws IllegalArgumentException if A is null
   */
  public static SparseLongSet diff(SparseLongSet A, SparseLongSet B) {

    checkArgument(A != null, "A is null");
    checkArgument(B != null, "B is null");

    if (A.isEmpty()) {
      return new SparseLongSet(0);
    } else if (B.isEmpty()) {
      return new SparseLongSet(A);
    } else if (A.equals(B)) {
      return new SparseLongSet(0);
    } else if (A.sameValue(B)) {
      return new SparseLongSet(0);
    }

    long[] ar = castToNonNull(A.elements);
    int ai = 0;
    int al = A.size;
    long[] br = castToNonNull(B.elements);
    int bi = 0;
    int bl = B.size;
    long[] cr = new long[al];
    // allocate enough (i.e. too much)
    int ci = 0;

    while (ai < al && bi < bl) {
      long cmp = (ar[ai] - br[bi]);

      // (accept element when only found in 'a')
      if (cmp > 0) { // a greater
        bi++;
      } else if (cmp < 0) { // b greater
        cr[ci++] = ar[ai];
        ai++;
      } else {
        ai++;
        bi++;
      }
    }

    // append a's tail if any
    if (ai < al) {
      int tail = al - ai;
      System.arraycopy(ar, ai, cr, ci, tail);
      ci += tail;
    }

    // now compact cr to 'just enough'
    ar = new long[ci];
    System.arraycopy(cr, 0, ar, 0, ci); // ar := cr
    return new SparseLongSet(ar);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder(6 * size);
    sb.append("{ ");
    if (elements != null) {
      for (int ii = 0; ii < size; ii++) {
        sb.append(elements[ii]);
        sb.append(' ');
      }
    }
    sb.append('}');
    return sb.toString();
  }

  /**
   * Reverse of toString(): "{2,3}" -&gt; [2,3]
   *
   * @throws IllegalArgumentException if str is null
   */
  public static long[] parseLongArray(String str) throws IllegalArgumentException {
    checkArgument(str != null, "str is null");
    int len = str.length();
    if (len < 2) {
      throw new IllegalArgumentException("malformed input: " + str);
    }
    if (str.charAt(0) != '{' || str.charAt(len - 1) != '}') {
      throw new NumberFormatException(str);
    }
    str = str.substring(1, len - 1);
    StringTokenizer tok = new StringTokenizer(str, " ,");

    // XXX not very efficient:
    TreeSet<Long> set = new TreeSet<>();
    while (tok.hasMoreTokens()) {
      set.add(Long.decode(tok.nextToken()));
    }
    long[] result = new long[set.size()];
    int i = 0;
    for (Long L : set) {
      result[i++] = L;
    }
    return result;
  }

  public static SparseLongSet singleton(int i) {
    if (i >= 0 && i < SINGLETON_CACHE_SIZE) {
      return singletonCache[i];
    } else {
      return new SparseLongSet(new long[] {i});
    }
  }

  public static SparseLongSet pair(long i, long j) {
    if (j > i) {
      return new SparseLongSet(new long[] {i, j});
    } else {
      return new SparseLongSet(new long[] {j, i});
    }
  }

  @Override
  public @Nullable LongSet intersection(LongSet that)
      throws IllegalArgumentException, UnimplementedError {
    checkArgument(that != null, "that == null");
    if (that instanceof SparseLongSet sparseLongSet) {
      MutableSparseLongSet temp = MutableSparseLongSet.make(this);
      temp.intersectWith(sparseLongSet);
      return temp;
    } else {
      return Assertions.UNREACHABLE("Unexpected: " + that.getClass());
    }
  }

  /**
   * @see LongSet#longIterator()
   */
  @Override
  public LongIterator longIterator() {
    return new LongIterator() {
      int i = 0;

      @Override
      public boolean hasNext() {
        return (i < size);
      }

      @Override
      public long next() throws NoSuchElementException {
        if (elements == null || i >= size) {
          throw new NoSuchElementException();
        }
        return elements[i++];
      }
    };
  }

  @Override
  public void foreach(LongSetAction action) {
    checkArgument(action != null, "null action");
    if (elements != null) {
      for (int i = 0; i < size; i++) action.act(elements[i]);
    }
  }

  @Override
  public void foreachExcluding(LongSet X, LongSetAction action) {
    checkArgument(X != null, "null X");
    checkArgument(action != null, "null action");
    if (elements == null) {
      return;
    }
    for (int i = 0; i < size; i++) {
      if (!X.contains(elements[i])) {
        action.act(elements[i]);
      }
    }
  }

  /**
   * @return the largest element in the set
   */
  @Override
  public final long max() throws IllegalStateException {
    if (elements == null) {
      throw new IllegalStateException("Illegal to ask max() on an empty int set");
    }
    return (size > 0) ? elements[size - 1] : -1;
  }

  /**
   * @param s the source set, or {@code null} to start with an empty set
   * @return a new set containing the input elements and {@code j}
   */
  public static SparseLongSet add(@Nullable SparseLongSet s, int j) {
    if (s == null || s.elements == null) {
      return SparseLongSet.singleton(j);
    }
    long[] resultElements = new long[s.size + 1];
    SparseLongSet result = new SparseLongSet(resultElements);
    int k = 0;
    int m = 0;
    while (k < s.size && s.elements[k] < j) {
      resultElements[k++] = s.elements[m++];
    }
    if (k == s.size) {
      resultElements[k] = j;
    } else {
      if (s.elements[k] == j) {
        result.size--;
      } else {
        resultElements[k++] = j;
      }
      while (k < result.size) {
        resultElements[k++] = s.elements[m++];
      }
    }
    return result;
  }

  @Override
  public boolean isSubset(LongSet that) throws IllegalArgumentException, UnimplementedError {
    checkArgument(that != null, "that == null");
    if (that instanceof SparseLongSet sparseLongSet) {
      return isSubsetInternal(sparseLongSet);
    } else {
      return Assertions.UNREACHABLE("Unexpected type " + that.getClass());
    }
  }

  @Override
  public boolean containsAny(LongSet set) {
    checkArgument(set != null, "set == null");
    if (set instanceof SparseLongSet sparseLongSet) {
      return containsAny(sparseLongSet);
    } else if (elements != null) {
      for (int i = 0; i < size; i++) {
        if (set.contains(elements[i])) {
          return true;
        }
      }
    }
    return false;
  }

  public boolean containsAny(SparseLongSet set) throws IllegalArgumentException {
    checkArgument(set != null, "set == null");
    if (elements == null || set.elements == null) {
      return false;
    }
    int i = 0;
    for (int j = 0; j < set.size; j++) {
      long x = set.elements[j];
      while (i < size && elements[i] < x) {
        i++;
      }
      if (i == size) {
        return false;
      } else if (elements[i] == x) {
        return true;
      }
    }
    return false;
  }
}
