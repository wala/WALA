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
package com.ibm.wala.fixpoint;

import com.ibm.wala.util.debug.Assertions;
import com.ibm.wala.util.debug.UnimplementedError;
import org.jspecify.annotations.Nullable;

/** An operator of the form lhs = op (rhs) */
public abstract class UnaryOperator<T extends IVariable<T>> extends AbstractOperator<T> {

  /**
   * Evaluates this equation.
   *
   * @param lhs the destination variable. Pass {@code null} only for side-effect operators that
   *     support an absent destination.
   * @return a constant defined by {@link FixedPointConstants} that reflects whether the lhs value
   *     changed
   */
  public abstract byte evaluate(@Nullable T lhs, T rhs);

  /** Create an equation which uses this operator Override in subclasses for efficiency. */
  public UnaryStatement<T> makeEquation(T lhs, T rhs) {
    return new BasicUnaryStatement<>(lhs, this, rhs);
  }

  public boolean isIdentity() {
    return false;
  }

  @Override
  public byte evaluate(T lhs, T[] rhs) throws UnimplementedError {
    // this should never be called. Use the other, more efficient form.
    return Assertions.UNREACHABLE();
  }
}
