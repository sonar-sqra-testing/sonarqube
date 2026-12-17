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
package org.sonar.ce.task.projectanalysis.measure;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class QualityGateStatusTest {

  private static final String SOME_TEXT = "some text";

  @Test
  public void oneArgConstructorThrowsNPEIfLevelArgIsNull() {
    assertThatThrownBy(() -> new QualityGateStatus(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void twoArgsConstructorThrowsNPEIfLevelArgIsNull() {
    assertThatThrownBy(() -> new QualityGateStatus(null, SOME_TEXT))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void oneArgConstructorSetsANullText() {
    QualityGateStatus qualityGateStatus = new QualityGateStatus(Measure.Level.OK);

    assertThat(qualityGateStatus.getStatus()).isEqualTo(Measure.Level.OK);
    assertThat(qualityGateStatus.getText()).isNull();
  }

  @Test
  public void twoArgsConstructorSetsText() {
    QualityGateStatus qualityGateStatus = new QualityGateStatus(Measure.Level.OK, SOME_TEXT);

    assertThat(qualityGateStatus.getStatus()).isEqualTo(Measure.Level.OK);
    assertThat(qualityGateStatus.getText()).isEqualTo(SOME_TEXT);

    assertThat(new QualityGateStatus(Measure.Level.OK, null).getText()).isNull();
  }

  @Test
  public void twoArgsConstructorSupportsNullTextArg() {
    assertThat(new QualityGateStatus(Measure.Level.OK, null).getText()).isNull();
  }

  @Test
  public void verifyEquals() {
    for (Measure.Level level : Measure.Level.values()) {
      QualityGateStatus status = new QualityGateStatus(level, null);
      assertThat(status).isEqualTo(status);
      assertThat(status).isEqualTo(new QualityGateStatus(level, null));
      assertThat(status).isNotEqualTo(new QualityGateStatus(level, "bar"));
      assertThat(status).isNotEqualTo(new QualityGateStatus(level, ""));
      assertThat(status).isNotNull();
    }
  }

  @Test
  public void verifyToString() {
    assertThat(new QualityGateStatus(Measure.Level.OK, "foo")).hasToString("QualityGateStatus{status=OK, text=foo}");
  }
}
