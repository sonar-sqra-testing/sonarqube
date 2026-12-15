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
package org.sonar.ce.task.projectanalysis.component;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class FileAttributesTest {
  @Test
  public void createProductionFile() {
    FileAttributes underTest = new FileAttributes(false, "java", 10, true,"C");

    assertThat(underTest.isUnitTest()).isFalse();
    assertThat(underTest.getLanguageKey()).isEqualTo("java");
    assertThat(underTest.getLines()).isEqualTo(10);
    assertThat(underTest.isMarkedAsUnchanged()).isTrue();
    assertThat(underTest.getOldRelativePath()).isEqualTo("C");
  }

  @Test
  public void createUnitTest() {
    FileAttributes underTest = new FileAttributes(true, "java", 10, false,"oldName");

    assertThat(underTest.isUnitTest()).isTrue();
    assertThat(underTest.getLanguageKey()).isEqualTo("java");
    assertThat(underTest.getLines()).isEqualTo(10);
    assertThat(underTest.isMarkedAsUnchanged()).isFalse();
    assertThat(underTest.getOldRelativePath()).isEqualTo("oldName");
  }

  @Test
  public void createWithoutOldName() {
    FileAttributes underTest = new FileAttributes(true, "TypeScript", 10, false, null);

    assertThat(underTest.isUnitTest()).isTrue();
    assertThat(underTest.getLanguageKey()).isEqualTo("TypeScript");
    assertThat(underTest.getLines()).isEqualTo(10);
    assertThat(underTest.getOldRelativePath()).isNull();
  }

  @Test
  public void createWithoutLanguage() {
    FileAttributes underTest = new FileAttributes(true, null, 10, false, null);

    assertThat(underTest.isUnitTest()).isTrue();
    assertThat(underTest.getLanguageKey()).isNull();
    assertThat(underTest.getLines()).isEqualTo(10);
  }

  @Test
  public void failWithIAEWhenLinesIs0() {
    assertThatThrownBy(() -> new FileAttributes(true, "java", 0, false, null))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Number of lines must be greater than zero");
  }

  @Test
  public void failWithIAEWhenLinesIsLessThan0() {
    assertThatThrownBy(() -> new FileAttributes(true, "java", -10, false, null))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Number of lines must be greater than zero");
  }

  @Test
  public void testToString() {
    assertThat(new FileAttributes(true, "java", 10, true, "bobo"))
      .hasToString("FileAttributes{languageKey='java', unitTest=true, lines=10, markedAsUnchanged=true, oldRelativePath='bobo'}");
    assertThat(new FileAttributes(false, null, 1, false, null))
      .hasToString("FileAttributes{languageKey='null', unitTest=false, lines=1, markedAsUnchanged=false, oldRelativePath='null'}");
  }
}
