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
package org.sonar.ce.task.projectanalysis.filemove;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class MatchTest {

  private static final String SOME_REPORT_KEY = "reportKey";
  private static final String SOME_KEY = "key";

  private Match underTest = new Match(SOME_KEY, SOME_REPORT_KEY);

  @Test
  public void constructorKeyArgumentCanBeNull() {
    new Match(null, SOME_REPORT_KEY);
  }

  @Test
  public void constructorReportKeyArgumentCanBeNull() {
    new Match(SOME_KEY, null);
  }

  @Test
  public void getDbKeyReturnsFirstConstructorArgument() {
    assertThat(underTest.dbUuid()).isEqualTo(SOME_KEY);
  }

  @Test
  public void getDbKeyReturnsSecondConstructorArgument() {
    assertThat(underTest.reportUuid()).isEqualTo(SOME_REPORT_KEY);
  }

  @Test
  public void equalsIsBasedOnBothProperties() {
    assertThat(underTest)
      .isEqualTo(new Match(SOME_KEY, SOME_REPORT_KEY))
      .isNotEqualTo(new Match("other key", SOME_REPORT_KEY))
      .isNotEqualTo(new Match(SOME_KEY, "other report key"))
      .isNotEqualTo(new Match(null, SOME_REPORT_KEY))
      .isNotEqualTo(new Match(SOME_KEY, null))
      .isNotEqualTo(new Match(null, null));
  }

  @Test
  public void hashcodeIsBaseOnBothProperties() {
    int hashCode = underTest.hashCode();
    assertThat(hashCode)
      .isEqualTo(new Match(SOME_KEY, SOME_REPORT_KEY).hashCode())
      .isNotEqualTo(new Match("other key", SOME_REPORT_KEY).hashCode())
      .isNotEqualTo(new Match(SOME_KEY, "other report key").hashCode())
      .isNotEqualTo(new Match(null, SOME_REPORT_KEY).hashCode())
      .isNotEqualTo(new Match(SOME_KEY, null).hashCode())
      .isNotEqualTo(new Match(null, null).hashCode());
  }

  @Test
  public void toStringPrintsBothProperties() {
    assertThat(underTest).hasToString("{key=>reportKey}");
  }
}
