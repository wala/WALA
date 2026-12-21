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
package com.ibm.wala.dataflow.graph;

import static com.google.common.base.Preconditions.checkArgument;

import com.ibm.wala.fixpoint.BitVectorVariable;
import com.ibm.wala.fixpoint.UnaryOperator;
import com.ibm.wala.util.intset.BitVector;
import com.ibm.wala.util.intset.BitVectorIntSet;
import org.jspecify.annotations.Nullable;

/** Operator OUT = (IN - kill) U gen */
public class BitVectorKillGen extends UnaryOperator<BitVectorVariable> {

  private final BitVectorIntSet kill;

  private final BitVectorIntSet gen;

  public BitVectorKillGen(BitVector kill, BitVector gen) {
    checkArgument(kill != null, "null kill");
    checkArgument(gen != null, "null gen");
    this.kill = new BitVectorIntSet(kill);
    this.gen = new BitVectorIntSet(gen);
  }

  // UnaryOperator allows a null lhs for side effects. This override requires a destination.
  @Override
  public byte evaluate(@SuppressWarnings("NullAway") BitVectorVariable lhs, BitVectorVariable rhs)
      throws IllegalArgumentException {
    checkArgument(rhs != null, "rhs == null");
    checkArgument(lhs != null, "lhs == null");
    BitVectorVariable U = new BitVectorVariable();
    BitVectorIntSet bv = new BitVectorIntSet();
    if (rhs.getValue() != null) {
      bv.addAll(rhs.getValue());
    }
    bv.removeAll(kill);
    bv.addAll(gen);
    U.addAll(bv.getBitVector());
    if (!lhs.sameValue(U)) {
      lhs.copyState(U);
      return CHANGED;
    } else {
      return NOT_CHANGED;
    }
  }

  @Override
  public String toString() {
    return "GenKill";
  }

  @Override
  public int hashCode() {
    return 9901 * kill.hashCode() + 1213 * gen.hashCode();
  }

  @Override
  public boolean equals(@Nullable Object o) {
    if (o instanceof BitVectorKillGen other) {
      return kill.sameValue(other.kill) && gen.sameValue(other.gen);
    } else {
      return false;
    }
  }
}
