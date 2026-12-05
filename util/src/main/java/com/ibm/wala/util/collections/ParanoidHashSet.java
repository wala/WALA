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
package com.ibm.wala.util.collections;

import java.io.Serial;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * a debugging aid. This implementation complains if you stick an object in here which appears to
 * use System.identityHashCode(), or if it detects more than BAD_HC collisions in the Set (possibly
 * indicated a bad hash function)
 */
public class ParanoidHashSet<T extends @Nullable Object> extends LinkedHashSet<T> {
  @Serial private static final long serialVersionUID = 30919839181133333L;

  /** A mapping from Integer (hashcode) -&gt; Set of objects */
  private final Map<Integer, Set<@NonNull T>> hcFreq;

  /** Maximum number of insertions tracked for each hash code. */
  private final int BAD_HC = 3;

  /**
   * @throws NullPointerException if s is null
   */
  public ParanoidHashSet(Collection<? extends T> s) throws NullPointerException {
    super(s.size());
    hcFreq = HashMapFactory.make(s.size());
    this.addAll(s);
  }

  public ParanoidHashSet() {
    hcFreq = HashMapFactory.make();
  }

  public ParanoidHashSet(int size) {
    super(size);
    hcFreq = HashMapFactory.make(size);
  }

  /**
   * Adds an element and checks hash codes for non-null elements.
   *
   * @throws AssertionError if assertions are enabled and the element inherits {@link
   *     Object#hashCode()} or its insertion exceeds the tracked collision limit
   */
  @Override
  public boolean add(T arg0) {
    ParanoidHashMap.assertOverridesHashCode(arg0);
    boolean result = super.add(arg0);
    if (result && arg0 != null) {

      int hc = arg0.hashCode();
      Set<@NonNull T> s = hcFreq.get(hc);
      if (s == null) {
        HashSet<@NonNull T> h = new LinkedHashSet<>(1);
        h.add(arg0);
        hcFreq.put(hc, h);
      } else {
        if (s.size() == BAD_HC) {
          for (T t : s) {
            System.err.println(t + " " + t.hashCode());
          }
          assert false : "bad hc " + arg0.getClass() + ' ' + arg0;
        } else {
          s.add(arg0);
        }
      }
    }
    return result;
  }
}
