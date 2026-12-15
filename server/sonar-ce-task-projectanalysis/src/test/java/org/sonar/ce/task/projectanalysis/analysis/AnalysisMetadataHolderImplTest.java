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
package org.sonar.ce.task.projectanalysis.analysis;

import com.tngtech.java.junit.dataprovider.DataProvider;
import com.tngtech.java.junit.dataprovider.DataProviderRunner;
import com.tngtech.java.junit.dataprovider.UseDataProvider;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.sonar.ce.task.projectanalysis.component.DefaultBranchImpl;
import org.sonar.core.platform.PlatformEditionProvider;
import org.sonar.db.component.BranchType;
import org.sonar.server.project.Project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.sonar.core.platform.EditionProvider.Edition;
import static org.sonar.db.component.BranchDto.DEFAULT_MAIN_BRANCH_NAME;
import static org.sonar.db.component.ComponentTesting.newPrivateProjectDto;

@RunWith(DataProviderRunner.class)
public class AnalysisMetadataHolderImplTest {

  private static final Analysis baseProjectAnalysis = new Analysis.Builder()
    .setUuid("uuid_1")
    .setCreatedAt(123456789L)
    .build();
  private static final long SOME_DATE = 10000000L;

  private final PlatformEditionProvider editionProvider = mock(PlatformEditionProvider.class);
  private final AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

  @Test
  public void setUuidThrowsNpeIsParameterIsNull() {
    assertThatThrownBy(() -> underTest.setUuid(null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("Analysis uuid can't be null");
  }

  @Test
  public void setUuidThrowsIseIfCalledTwice() {
    underTest.setUuid("org1");

    assertThatThrownBy(() -> underTest.setUuid("org1"))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Analysis uuid has already been set");
  }

  @Test
  public void getAnalysisDateReturnsDateWithSameTimeAsTheOneSetWithSetAnalysisDate() {

    underTest.setAnalysisDate(SOME_DATE);

    assertThat(underTest.getAnalysisDate()).isEqualTo(SOME_DATE);
  }

  @Test
  public void getNewCodeReferenceBranch() {

    String newCodeReferenceBranch = "newCodeReferenceBranch";
    underTest.setNewCodeReferenceBranch(newCodeReferenceBranch);

    assertThat(underTest.getNewCodeReferenceBranch()).hasValue(newCodeReferenceBranch);
  }

  @Test
  public void getNewCodeReferenceBranchReturnEmptyWhenHolderIsNotInitialized() {

    assertThat(underTest.getNewCodeReferenceBranch()).isEmpty();
  }

  @Test
  public void setNewCodeReferenceBranchThrowsIseWhenCalledTwice() {

    String newCodeReferenceBranch = "newCodeReferenceBranch";
    underTest.setNewCodeReferenceBranch(newCodeReferenceBranch);

    assertThatThrownBy(() -> underTest.setNewCodeReferenceBranch(newCodeReferenceBranch))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("newCodeReferenceBranch has already been set");
  }

  @Test
  public void getAnalysisDateThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getAnalysisDate())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Analysis date has not been set");
  }

  @Test
  public void setAnalysisDateThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setAnalysisDate(SOME_DATE);

    assertThatThrownBy(() -> underTest.setAnalysisDate(SOME_DATE))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Analysis date has already been set");
  }

  @Test
  public void hasAnalysisDateBeenSetReturnsFalseWhenHolderIsNotInitialized() {
    assertThat(new AnalysisMetadataHolderImpl(editionProvider).hasAnalysisDateBeenSet()).isFalse();
  }

  @Test
  public void hasAnalysisDateBeenSetReturnsTrueWhenHolderDateIsSet() {
    AnalysisMetadataHolderImpl holder = new AnalysisMetadataHolderImpl(editionProvider);
    holder.setAnalysisDate(46532);
    assertThat(holder.hasAnalysisDateBeenSet()).isTrue();
  }

  @Test
  public void isFirstAnalysisReturnTrue() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setBaseAnalysis(null);
    assertThat(underTest.isFirstAnalysis()).isTrue();
  }

  @Test
  public void isFirstAnalysisReturnFalse() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setBaseAnalysis(baseProjectAnalysis);
    assertThat(underTest.isFirstAnalysis()).isFalse();
  }

  @Test
  public void isFirstAnalysisThrowsIseWhenBaseProjectSnapshotIsNotSet() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).isFirstAnalysis())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Base project snapshot has not been set");
  }

  @Test
  public void baseProjectSnapshotThrowsIseWhenBaseProjectSnapshotIsNotSet() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getBaseAnalysis())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Base project snapshot has not been set");
  }

  @Test
  public void setBaseProjectSnapshotThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setBaseAnalysis(baseProjectAnalysis);

    assertThatThrownBy(() -> underTest.setBaseAnalysis(baseProjectAnalysis))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Base project snapshot has already been set");
  }

  @Test
  public void isCrossProjectDuplicationEnabledReturnTrue() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setCrossProjectDuplicationEnabled(true);

    assertThat(underTest.isCrossProjectDuplicationEnabled()).isTrue();
  }

  @Test
  public void isCrossProjectDuplicationEnabledReturnFalse() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setCrossProjectDuplicationEnabled(false);

    assertThat(underTest.isCrossProjectDuplicationEnabled()).isFalse();
  }

  @Test
  public void isCrossProjectDuplicationEnabledThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).isCrossProjectDuplicationEnabled())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Cross project duplication flag has not been set");
  }

  @Test
  public void setIsCrossProjectDuplicationEnabledThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setCrossProjectDuplicationEnabled(true);

    assertThatThrownBy(() -> underTest.setCrossProjectDuplicationEnabled(false))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Cross project duplication flag has already been set");
  }

  @Test
  public void setBranch() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setBranch(new DefaultBranchImpl(DEFAULT_MAIN_BRANCH_NAME));

    assertThat(underTest.getBranch().getName()).isEqualTo("main");
  }

  @Test
  public void getBranchThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getBranch())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Branch has not been set");
  }

  @Test
  public void setBranchThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setBranch(new DefaultBranchImpl(DEFAULT_MAIN_BRANCH_NAME));

    assertThatThrownBy(() -> underTest.setBranch(new DefaultBranchImpl("main")))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Branch has already been set");
  }

  @Test
  @UseDataProvider("anyEditionIncludingNone")
  public void setBranchDoesNotFailIfMainBranchOnAnyEdition(@Nullable Edition edition) {
    when(editionProvider.get()).thenReturn(Optional.ofNullable(edition));
    Branch branch = mock(Branch.class);
    when(branch.isMain()).thenReturn(true);
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setBranch(branch);

    assertThat(underTest.getBranch()).isSameAs(branch);
  }

  @Test
  @UseDataProvider("anyEditionIncludingNoneButCommunity")
  public void setBranchDoesNotFailIfNonMainOnAnyEditionButCommunity(@Nullable Edition edition) {
    when(editionProvider.get()).thenReturn(Optional.ofNullable(edition));
    Branch branch = mock(Branch.class);
    when(branch.isMain()).thenReturn(false);
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setBranch(branch);

    assertThat(underTest.getBranch()).isSameAs(branch);
  }

  @Test
  public void setBranchFailsIfNonMainBranchOnCommunityEdition() {
    when(editionProvider.get()).thenReturn(Optional.of(Edition.COMMUNITY));
    Branch branch = mock(Branch.class);
    when(branch.isMain()).thenReturn(false);
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    assertThatThrownBy(() -> underTest.setBranch(branch))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Branches and Pull Requests are not supported in Community Edition");
  }

  @DataProvider
  public static Object[][] anyEditionIncludingNone() {
    return Stream.concat(
        Stream.of((Edition) null),
        Arrays.stream(Edition.values()))
      .map(t -> new Object[] {t})
      .toArray(Object[][]::new);
  }

  @DataProvider
  public static Object[][] anyEditionIncludingNoneButCommunity() {
    return Stream.concat(
        Stream.of((Edition) null),
        Arrays.stream(Edition.values())).filter(t -> t != Edition.COMMUNITY)
      .map(t -> new Object[] {t})
      .toArray(Object[][]::new);
  }

  @Test
  public void setPullRequestId() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    String pullRequestId = "pr-123";
    underTest.setPullRequestKey(pullRequestId);

    assertThat(underTest.getPullRequestKey()).isEqualTo(pullRequestId);
  }

  @Test
  public void getPullRequestIdThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getPullRequestKey())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Pull request key has not been set");
  }

  @Test
  public void setPullRequestIdThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setPullRequestKey("pr-123");

    assertThatThrownBy(() -> underTest.setPullRequestKey("pr-234"))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Pull request key has already been set");
  }

  @Test
  public void setAndGetProject() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    Project project = Project.from(newPrivateProjectDto());
    underTest.setProject(project);

    assertThat(underTest.getProject()).isSameAs(project);
  }

  @Test
  public void getProjectThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getProject())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Project has not been set");
  }

  @Test
  public void setProjectThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setProject(Project.from(newPrivateProjectDto()));

    assertThatThrownBy(() -> underTest.setProject(Project.from(newPrivateProjectDto())))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Project has already been set");
  }

  @Test
  public void getRootComponentRef() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    underTest.setRootComponentRef(10);

    assertThat(underTest.getRootComponentRef()).isEqualTo(10);
  }

  @Test
  public void getRootComponentRefThrowsIseWhenHolderIsNotInitialized() {
    assertThatThrownBy(() -> new AnalysisMetadataHolderImpl(editionProvider).getRootComponentRef())
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Root component ref has not been set");
  }

  @Test
  public void setRootComponentRefThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setRootComponentRef(10);

    assertThatThrownBy(() -> underTest.setRootComponentRef(9))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Root component ref has already been set");
  }

  @Test
  public void getPullRequestBranchReturnsTrue() {
    Branch branch = mock(Branch.class);
    when(branch.getType()).thenReturn(BranchType.PULL_REQUEST);

    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setBranch(branch);

    assertThat(underTest.isPullRequest()).isTrue();
  }

  @Test
  public void setScmRevisionThrowsIseWhenCalledTwice() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setScmRevision("bd56dab");

    assertThatThrownBy(() -> underTest.setScmRevision("bd56dab"))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("ScmRevision has already been set");
  }

  @Test
  public void getScmRevisionReturnsEmptyIfScmRevisionIsNotInitialized() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);

    assertThat(underTest.getScmRevision()).isNotPresent();
  }

  @Test
  public void getScmRevisionReturnsScmRevisionIfScmRevisionIsInitialized() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setScmRevision("bd56dab");
    assertThat(underTest.getScmRevision()).hasValue("bd56dab");
  }

  @Test
  public void getScmRevisionDoesNotReturnEmptyString() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setScmRevision("");
    assertThat(underTest.getScmRevision()).isEmpty();
  }

  @Test
  public void getScmRevisionDoesNotReturnBlankString() {
    AnalysisMetadataHolderImpl underTest = new AnalysisMetadataHolderImpl(editionProvider);
    underTest.setScmRevision("    ");
    assertThat(underTest.getScmRevision()).isEmpty();
  }

  @Test
  public void isBranchReturnsTrueForInitializedBranch() {
    Branch branch = mock(Branch.class);
    when(branch.getType()).thenReturn(BranchType.BRANCH);
    underTest.setBranch(branch);

    assertThat(underTest.isBranch()).isTrue();
  }

  @Test
  public void isBranchReturnsFalseForPr() {
    Branch branch = mock(Branch.class);
    when(branch.getType()).thenReturn(BranchType.PULL_REQUEST);
    underTest.setBranch(branch);

    assertThat(underTest.isBranch()).isFalse();
  }

  @Test
  public void isBranchThrowsISEForNotInitializedBranch() {
    assertThatThrownBy(underTest::isBranch)
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Branch has not been set");
  }
}
