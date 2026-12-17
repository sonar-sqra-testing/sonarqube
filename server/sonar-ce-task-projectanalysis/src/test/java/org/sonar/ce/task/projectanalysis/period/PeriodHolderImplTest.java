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
package org.sonar.ce.task.projectanalysis.period;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class PeriodHolderImplTest {


  private PeriodHolderImpl underTest = new PeriodHolderImpl();

  @Test
  public void getPeriod() {
    Period period = createPeriod();
    underTest.setPeriod(period);

    assertThat(underTest.getPeriod()).isEqualTo(period);
  }

  @Test
  public void getPeriodThrowsIllegalStateExceptionIfNotInitialized() {
    assertThatThrownBy(() ->  new PeriodHolderImpl().getPeriod())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Period have not been initialized yet");
  }

  @Test
  public void setPeriodThrowsIseIfAlreadyInitialized() {
    assertThatThrownBy(() -> {
      underTest.setPeriod(createPeriod());
      underTest.setPeriod(createPeriod());
    })
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Period have already been initialized");
  }

  @Test
  public void hasPeriodReturnsFalseIfHolderIsEmpty() {
    underTest.setPeriod(null);
    assertThat(underTest.hasPeriod()).isFalse();
  }

  @Test
  public void hasPeriodDateReturnsFalseIfDateIsNull() {
    underTest.setPeriod(createPeriodWithoutDate());
    assertThat(underTest.hasPeriod()).isTrue();
    assertThat(underTest.hasPeriodDate()).isFalse();
  }

  @Test
  public void hasPeriodReturnsTrueOnlyIfPeriodExistsInHolder() {
    underTest.setPeriod(createPeriod());
    assertThat(underTest.hasPeriod()).isTrue();
    assertThat(underTest.hasPeriodDate()).isTrue();
  }

  @Test
  public void hasPeriodThrowsIseIfNotInitialized() {
    assertThatThrownBy(() -> underTest.hasPeriod())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Period have not been initialized yet");
  }

  private static Period createPeriod() {
    return new Period(1 + "mode", null, 1000L);
  }

  private static Period createPeriodWithoutDate() {
    return new Period(1 + "mode", null, null);
  }
}
