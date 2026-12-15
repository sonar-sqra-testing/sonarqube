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
package org.sonar.ce.task.projectanalysis.api.measurecomputer;

import org.junit.Test;
import org.sonar.api.ce.measure.Component;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ComponentImplTest {

  @Test
  public void createProject() {
    ComponentImpl component = new ComponentImpl("Project", Component.Type.PROJECT, null);

    assertThat(component.getKey()).isEqualTo("Project");
    assertThat(component.getType()).isEqualTo(Component.Type.PROJECT);
  }

  @Test
  public void createSourceFile() {
    ComponentImpl component = new ComponentImpl("File", Component.Type.FILE, new ComponentImpl.FileAttributesImpl("xoo", false));

    assertThat(component.getType()).isEqualTo(Component.Type.FILE);
    assertThat(component.getFileAttributes().getLanguageKey()).isEqualTo("xoo");
    assertThat(component.getFileAttributes().isUnitTest()).isFalse();
  }

  @Test
  public void createTestFile() {
    ComponentImpl component = new ComponentImpl("File", Component.Type.FILE, new ComponentImpl.FileAttributesImpl(null, true));

    assertThat(component.getType()).isEqualTo(Component.Type.FILE);
    assertThat(component.getFileAttributes().isUnitTest()).isTrue();
    assertThat(component.getFileAttributes().getLanguageKey()).isNull();
  }

  @Test
  public void failWithISEWhenCallingGetFileAttributesOnNotFile() {
    assertThatThrownBy(() -> {
      ComponentImpl component = new ComponentImpl("Project", Component.Type.PROJECT, null);
      component.getFileAttributes();
    })
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Only component of type FILE have a FileAttributes object");
  }

  @Test
  public void failWithIAEWhenTryingToCreateAFileWithoutFileAttributes() {
    assertThatThrownBy(() -> new ComponentImpl("File", Component.Type.FILE, null))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessageContaining("omponent of type FILE must have a FileAttributes object");
  }

  @Test
  public void failWithIAEWhenTryingToCreateNotAFileWithFileAttributes() {
    assertThatThrownBy(() -> new ComponentImpl("Project", Component.Type.PROJECT, new ComponentImpl.FileAttributesImpl(null, true)))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Only component of type FILE have a FileAttributes object");
  }

  @Test
  public void failWithNPEWhenCreatingComponentWithoutKey() {
    assertThatThrownBy(() -> new ComponentImpl(null, Component.Type.PROJECT, null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("Key cannot be null");
  }

  @Test
  public void failWithNPEWhenCreatingComponentWithoutType() {
    assertThatThrownBy(() -> new ComponentImpl("Project", null, null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("Type cannot be null");
  }

  @Test
  public void testEqualsAndHashcode() {
    ComponentImpl component = new ComponentImpl("Project1", Component.Type.PROJECT, null);
    ComponentImpl sameComponent = new ComponentImpl("Project1", Component.Type.PROJECT, null);
    ComponentImpl anotherComponent = new ComponentImpl("Project2", Component.Type.PROJECT, null);

    assertThat(component)
      .isEqualTo(component)
      .isEqualTo(sameComponent)
      .isNotEqualTo(anotherComponent)
      .isNotNull()
      .hasSameHashCodeAs(component)
      .hasSameHashCodeAs(sameComponent);
    assertThat(component.hashCode()).isNotEqualTo(anotherComponent.hashCode());
  }

  @Test
  public void testToString() {
    assertThat(new ComponentImpl("File", Component.Type.FILE, new ComponentImpl.FileAttributesImpl("xoo", true)))
      .hasToString("ComponentImpl{key=File, type='FILE', fileAttributes=FileAttributesImpl{languageKey='xoo', unitTest=true}}");
  }
}
