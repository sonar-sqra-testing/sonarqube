/*
 * SonarQube
 * Copyright (C) SonarSource Sàrl
 * mailto:info AT sonarsource DOT com
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */
package org.sonar.ce.task.projectanalysis.formula.counter;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class LongValueTest {
  @Test
  public void newlyCreatedLongVariationValueIsUnsetAndHasValue0() {
    verifyUnsetVariationValue(new LongValue());
  }

  @Test
  public void incrementLongSetsLongVariationValueAndIncrementsValue() {
    verifySetVariationValue(new LongValue().increment(10L), 10L);
  }

  @Test
  public void incrementLongVariationValueHasNoEffectIfArgIsNull() {
    verifyUnsetVariationValue(new LongValue().increment(null));
  }

  @Test
  public void incrementLongVariationValueHasNoEffectIfArgIsUnset() {
    verifyUnsetVariationValue(new LongValue().increment(new LongValue()));
  }

  @Test
  public void incrementLongVariationValueIncrementsByTheValueOfTheArg() {
    LongValue source = new LongValue().increment(10L);
    LongValue target = new LongValue().increment(source);

    verifySetVariationValue(target, 10L);
  }

  @Test
  public void multipleCallsToIncrementLongVariationValueIncrementsByTheValueOfTheArg() {
    LongValue target = new LongValue()
      .increment(new LongValue().increment(35L))
      .increment(new LongValue().increment(10L));

    verifySetVariationValue(target, 45L);
  }

  @Test
  public void multiplesCallsToIncrementLongIncrementTheValue() {
    LongValue variationValue = new LongValue()
      .increment(10L)
      .increment(95L);

    verifySetVariationValue(variationValue, 105L);
  }

  private static void verifyUnsetVariationValue(LongValue variationValue) {
    assertThat(variationValue.isSet()).isFalse();
    assertThat(variationValue.getValue()).isZero();
  }

  private static void verifySetVariationValue(LongValue variationValue, long expected) {
    assertThat(variationValue.isSet()).isTrue();
    assertThat(variationValue.getValue()).isEqualTo(expected);
  }
}
