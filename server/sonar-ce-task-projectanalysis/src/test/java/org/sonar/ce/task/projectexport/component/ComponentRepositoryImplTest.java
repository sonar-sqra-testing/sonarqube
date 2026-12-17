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
package org.sonar.ce.task.projectexport.component;

import org.junit.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ComponentRepositoryImplTest {
  private static final int SOME_REF = 121;
  private static final String SOME_UUID = "uuid";


  private ComponentRepositoryImpl underTest = new ComponentRepositoryImpl();

  @Test
  public void registerThrowsNPEIfUuidIsNull() {
    assertThatThrownBy(() -> underTest.register(SOME_REF, null, true))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("uuid can not be null");
  }

  @Test
  public void registerThrowsIAESameUuidAddedWithDifferentRefs() {
    underTest.register(SOME_REF, SOME_UUID, true);

    assertThatThrownBy(() -> underTest.register(946512, SOME_UUID, true))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Uuid '" + SOME_UUID + "' already registered under ref '" + SOME_REF + "' in repository");
  }

  @Test
  public void registerThrowsIAESameUuidAddedWithAsFile() {
    underTest.register(SOME_REF, SOME_UUID, true);

    assertThatThrownBy(() -> underTest.register(SOME_REF, SOME_UUID, false))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Uuid '" + SOME_UUID + "' already registered but as a File");
  }

  @Test
  public void registerThrowsIAESameUuidAddedWithAsNotFile() {
    underTest.register(SOME_REF, SOME_UUID, false);

    assertThatThrownBy(() -> underTest.register(SOME_REF, SOME_UUID, true))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Uuid '" + SOME_UUID + "' already registered but not as a File");
  }

  @Test
  public void getRefThrowsNPEIfUuidIsNull() {
    assertThatThrownBy(() -> underTest.getRef(null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("uuid can not be null");
  }

  @Test
  public void getRefThrowsISEIfUuidNotInRepository() {
    assertThatThrownBy(() -> underTest.getRef(SOME_UUID))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("No reference registered in the repository for uuid '" + SOME_UUID + "'");
  }

  @Test
  public void getRefReturnsRefAddedWithRegisterWhenFile() {
    underTest.register(SOME_REF, SOME_UUID, true);

    assertThat(underTest.getRef(SOME_UUID)).isEqualTo(SOME_REF);
  }

  @Test
  public void getRefReturnsRefAddedWithRegisterWhenNotFile() {
    underTest.register(SOME_REF, SOME_UUID, false);

    assertThat(underTest.getRef(SOME_UUID)).isEqualTo(SOME_REF);
  }

  @Test
  public void getFileUuidsReturnsEmptyWhenRepositoryIsEmpty() {
    assertThat(underTest.getFileUuids()).isEmpty();
  }

  @Test
  public void getFileUuidsReturnsUuidsOfOnlyComponentsAddedWithFileFlagIsTrue() {
    underTest.register(SOME_REF, "file id 1", true);
    underTest.register(546, SOME_UUID, false);
    underTest.register(987, "file id 2", true);
    underTest.register(123, "not file id", false);

    assertThat(underTest.getFileUuids()).containsOnly("file id 1", "file id 2");
  }
}
