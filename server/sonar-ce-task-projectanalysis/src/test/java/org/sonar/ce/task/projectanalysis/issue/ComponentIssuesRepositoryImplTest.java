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
package org.sonar.ce.task.projectanalysis.issue;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import org.sonar.ce.task.projectanalysis.component.Component;
import org.sonar.core.issue.DefaultIssue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.sonar.api.issue.Issue.STATUS_IN_SANDBOX;
import static org.sonar.ce.task.projectanalysis.component.ReportComponent.builder;

public class ComponentIssuesRepositoryImplTest {


  static final Component FILE_1 = builder(Component.Type.FILE, 1).build();
  static final Component FILE_2 = builder(Component.Type.FILE, 2).build();

  static final DefaultIssue DUMB_ISSUE = new DefaultIssue().setKey("ISSUE");

  ComponentIssuesRepositoryImpl sut = new ComponentIssuesRepositoryImpl();

  @Test
  public void getIssues() {
    sut.setIssues(FILE_1, Arrays.asList(DUMB_ISSUE));

    assertThat(sut.getIssues(FILE_1)).containsOnly(DUMB_ISSUE);
  }

  @Test
  public void noIssuesOnDir() {
    assertThat(sut.getIssues(builder(Component.Type.DIRECTORY, 1).build())).isEmpty();
  }

  @Test
  public void setEmptyIssues() {
    sut.setIssues(FILE_1, Collections.emptyList());

    assertThat(sut.getIssues(FILE_1)).isEmpty();
  }

  @Test
  public void failWithNpeWhenSettingIssuesWithNullComponent() {
    assertThatThrownBy(() -> sut.setIssues(null, Arrays.asList(DUMB_ISSUE)))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("component cannot be null");
  }

  @Test
  public void failWithNpeWhenSettingIssuesWithNullIssues() {
    assertThatThrownBy(() -> sut.setIssues(FILE_1, null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("issues cannot be null");
  }

  @Test
  public void failWithIaeWhenGettingIssuesOnDifferentComponent() {
    assertThatThrownBy(() -> {
      sut.setIssues(FILE_1, Arrays.asList(DUMB_ISSUE));
      sut.getIssues(FILE_2);
    })
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Only issues from component '1' are available, but wanted component is '2'.");
  }

  @Test
  public void failWithIseWhenGettingIssuesButIssuesAreNull() {
    assertThatThrownBy(() -> {
      sut.getIssues(FILE_1);
    })
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Issues have not been initialized");
  }

  @Test
  public void getNotSandboxedIssuesFiltersOutSandboxIssues() {
    DefaultIssue openIssue = new DefaultIssue().setKey("OPEN").setStatus("OPEN");
    DefaultIssue sandboxIssue = new DefaultIssue().setKey("SANDBOX").setStatus(STATUS_IN_SANDBOX);
    DefaultIssue closedIssue = new DefaultIssue().setKey("CLOSED").setStatus("CLOSED");

    sut.setIssues(FILE_1, Arrays.asList(openIssue, sandboxIssue, closedIssue));

    assertThat(sut.getNotSandboxedIssues(FILE_1)).containsOnly(openIssue, closedIssue);
  }

  @Test
  public void getNotSandboxedIssuesReturnsEmptyWhenOnlySandboxIssues() {
    DefaultIssue sandboxIssue1 = new DefaultIssue().setKey("SANDBOX1").setStatus(STATUS_IN_SANDBOX);
    DefaultIssue sandboxIssue2 = new DefaultIssue().setKey("SANDBOX2").setStatus(STATUS_IN_SANDBOX);

    sut.setIssues(FILE_1, Arrays.asList(sandboxIssue1, sandboxIssue2));

    assertThat(sut.getNotSandboxedIssues(FILE_1)).isEmpty();
  }

  @Test
  public void getNotSandboxedIssuesReturnsAllWhenNoSandboxIssues() {
    DefaultIssue openIssue = new DefaultIssue().setKey("OPEN").setStatus("OPEN");
    DefaultIssue closedIssue = new DefaultIssue().setKey("CLOSED").setStatus("CLOSED");

    sut.setIssues(FILE_1, Arrays.asList(openIssue, closedIssue));

    assertThat(sut.getNotSandboxedIssues(FILE_1)).containsOnly(openIssue, closedIssue);
  }

  @Test
  public void getNotSandboxedIssuesReturnsEmptyWhenNoIssues() {
    sut.setIssues(FILE_1, Collections.emptyList());

    assertThat(sut.getNotSandboxedIssues(FILE_1)).isEmpty();
  }

  @Test
  public void getNotSandboxedIssuesFailWithIaeWhenGettingIssuesOnDifferentComponent() {
    assertThatThrownBy(() -> {
      sut.setIssues(FILE_1, Arrays.asList(DUMB_ISSUE));
      sut.getNotSandboxedIssues(FILE_2);
    })
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Only issues from component '1' are available, but wanted component is '2'.");
  }

  @Test
  public void getNotSandboxedIssuesFailWithIseWhenIssuesAreNull() {
    assertThatThrownBy(() -> {
      sut.getNotSandboxedIssues(FILE_1);
    })
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Issues have not been initialized");
  }
}
