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

import com.google.common.base.Function;
import com.google.common.collect.ImmutableSet;
import com.tngtech.java.junit.dataprovider.DataProvider;
import com.tngtech.java.junit.dataprovider.DataProviderRunner;
import com.tngtech.java.junit.dataprovider.UseDataProvider;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.sonar.ce.task.projectanalysis.component.Component.Type;

import static com.google.common.base.Predicates.equalTo;
import static com.google.common.base.Predicates.in;
import static com.google.common.base.Predicates.not;
import static com.google.common.collect.FluentIterable.from;
import static java.util.Arrays.asList;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@RunWith(DataProviderRunner.class)
public class CrawlerDepthLimitTest {
  private static final Set<Type> REPORT_TYPES = Arrays.stream(Type.values()).filter(Type::isReportType).collect(Collectors.toSet());
  private static final Set<Type> VIEWS_TYPES = Arrays.stream(Type.values()).filter(Type::isViewsType).collect(Collectors.toSet());


  @Test
  public void projectIsSameAsOnlyProjectType() {
    assertIsSameAs(CrawlerDepthLimit.PROJECT, Type.PROJECT);
  }

  @Test
  public void projectIsDeeperThanNoType() {
    for (Type type : Type.values()) {
      assertThat(CrawlerDepthLimit.PROJECT.isDeeperThan(type)).as("isHigherThan(%s)", type).isFalse();
    }
  }

  @Test
  public void projectIsHigherThanAllReportTypesButProject() {
    assertThat(CrawlerDepthLimit.PROJECT.isHigherThan(Type.PROJECT)).isFalse();
    for (Type reportType : from(REPORT_TYPES).filter(not(equalTo(Type.PROJECT)))) {
      assertThat(CrawlerDepthLimit.PROJECT.isHigherThan(reportType)).as("isHigherThan(%s)", reportType).isTrue();
    }
  }

  @Test
  public void projectIsDeeperThanNoViewsTypes() {
    for (Type viewsType : VIEWS_TYPES) {
      assertThat(CrawlerDepthLimit.PROJECT.isDeeperThan(viewsType)).as("isDeeperThan(%s)", viewsType).isFalse();
    }
  }

  @Test
  public void projectIsHigherThanNoViewsTypes() {
    assertIsHigherThanViewsType(CrawlerDepthLimit.PROJECT);
  }

  @Test
  public void directoryIsSameAsOnlyDirectoryType() {
    assertIsSameAs(CrawlerDepthLimit.DIRECTORY, Type.DIRECTORY);
  }

  @Test
  public void directoryIsDeeperThanNoViewsTypes() {
    assertIsDeeperThanViewsType(CrawlerDepthLimit.DIRECTORY);
  }

  @Test
  public void directoryIsDeeperThanOnlyProjectReportType() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.DIRECTORY, Type.PROJECT);
  }

  @Test
  public void directoryIsHigherThanOnlyFile() {
    assertIsHigherThanReportType(CrawlerDepthLimit.DIRECTORY, Type.FILE);
  }

  @Test
  public void directoryIsHigherThanNoViewsType() {
    assertIsHigherThanViewsType(CrawlerDepthLimit.DIRECTORY);
  }

  @Test
  public void fileIsSameAsOnlyFileType() {
    assertIsSameAs(CrawlerDepthLimit.FILE, Type.FILE);
  }

  @Test
  public void fileIsDeeperThanNoViewsTypes() {
    for (Type viewsType : VIEWS_TYPES) {
      assertThat(CrawlerDepthLimit.FILE.isDeeperThan(viewsType)).as("isDeeperThan(%s)", viewsType).isFalse();
    }
  }

  @Test
  public void fileIsHigherThanNoViewsTypes() {
    assertIsHigherThanViewsType(CrawlerDepthLimit.FILE);
  }

  @Test
  public void fileIsHigherThanNoReportTypes() {
    assertIsHigherThanReportType(CrawlerDepthLimit.FILE);
  }

  @Test
  public void fileIsDeeperThanOnlyProjectModuleAndDirectoryReportTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.FILE, Type.PROJECT, Type.DIRECTORY);
  }

  @Test
  public void viewIsSameAsOnlyViewType() {
    assertIsSameAs(CrawlerDepthLimit.VIEW, Type.VIEW);
  }

  @Test
  public void viewIsDeeperThanNoType() {
    for (Type type : Type.values()) {
      assertThat(CrawlerDepthLimit.VIEW.isDeeperThan(type)).as("isDeeperThan(%s)", type).isFalse();
    }
  }

  @Test
  public void viewIsHigherThanAllViewsTypesButView() {
    assertThat(CrawlerDepthLimit.VIEW.isHigherThan(Type.VIEW)).isFalse();
    for (Type viewsType : from(VIEWS_TYPES).filter(not(equalTo(Type.VIEW)))) {
      assertThat(CrawlerDepthLimit.VIEW.isHigherThan(viewsType)).as("isHigherThan(%s)", viewsType).isTrue();
    }
  }

  @Test
  public void viewIsHigherThanNoReportTypes() {
    assertIsHigherThanReportType(CrawlerDepthLimit.VIEW);
  }

  @Test
  public void viewIsDeeperThanNoReportTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.VIEW);
  }

  @Test
  public void viewIsDeeperThanNoViewsTypes() {
    assertIsDeeperThanViewsType(CrawlerDepthLimit.VIEW);
  }

  @Test
  public void subviewIsSameAsOnlySubviewType() {
    assertIsSameAs(CrawlerDepthLimit.SUBVIEW, Type.SUBVIEW);
  }

  @Test
  public void subviewIsHigherThanNoReportTypes() {
    assertIsHigherThanReportType(CrawlerDepthLimit.SUBVIEW);
  }

  @Test
  public void subviewIsDeeperThanNoReportTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.SUBVIEW);
  }

  @Test
  public void subviewIsDeeperThanOnlyViewViewsTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.SUBVIEW, Type.VIEW);
  }

  @Test
  public void projectViewIsSameAsOnlyProjectViewType() {
    assertIsSameAs(CrawlerDepthLimit.PROJECT_VIEW, Type.PROJECT_VIEW);
  }

  @Test
  public void projectViewIsHigherThanNoReportTypes() {
    assertIsHigherThanReportType(CrawlerDepthLimit.PROJECT_VIEW);
  }

  @Test
  public void projectViewIsDeeperThanNoReportTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.PROJECT_VIEW);
  }

  @Test
  public void projectViewIsDeeperThanViewsAndSubviewsViewsTypes() {
    assertIsDeeperThanViewsType(CrawlerDepthLimit.PROJECT_VIEW, Type.VIEW, Type.SUBVIEW);
  }

  @Test
  public void leavesIsSameAsFileAndProjectView() {
    assertThat(CrawlerDepthLimit.LEAVES.isSameAs(Type.FILE)).isTrue();
    assertThat(CrawlerDepthLimit.LEAVES.isSameAs(Type.PROJECT_VIEW)).isTrue();
    for (Type type : from(asList(Type.values())).filter(not(in(ImmutableSet.of(Type.FILE, Type.PROJECT_VIEW))))) {
      assertThat(CrawlerDepthLimit.LEAVES.isSameAs(type)).isFalse();
    }
  }

  @Test
  public void leavesIsDeeperThanProjectModuleAndDirectoryReportTypes() {
    assertIsDeeperThanReportType(CrawlerDepthLimit.LEAVES, Type.PROJECT, Type.DIRECTORY);
  }

  @Test
  public void leavesIsDeeperThanViewAndSubviewViewsTypes() {
    assertIsDeeperThanViewsType(CrawlerDepthLimit.LEAVES, Type.VIEW, Type.SUBVIEW);
  }

  @Test
  public void leavesIsHigherThanNoReportTypes() {
    assertIsHigherThanReportType(CrawlerDepthLimit.LEAVES);
  }

  @Test
  public void leavesIsHigherThanNoViewsTypes() {
    assertIsHigherThanViewsType(CrawlerDepthLimit.LEAVES);
  }

  private void assertIsSameAs(CrawlerDepthLimit crawlerDepthLimit, Type expectedType) {
    assertThat(crawlerDepthLimit.isSameAs(expectedType)).isTrue();
    for (Type type : from(asList(Type.values())).filter(not(equalTo(expectedType)))) {
      assertThat(crawlerDepthLimit.isSameAs(type)).isFalse();
    }
  }

  private void assertIsHigherThanReportType(CrawlerDepthLimit depthLimit, Type... types) {
    for (Type type : types) {
      assertThat(depthLimit.isHigherThan(type)).as("isHigherThan(%s)", type).isTrue();
    }
    for (Type reportType : from(REPORT_TYPES).filter(not(in(asList(types))))) {
      assertThat(depthLimit.isHigherThan(reportType)).as("isHigherThan(%s)", reportType).isFalse();
    }
  }

  private void assertIsHigherThanViewsType(CrawlerDepthLimit depthLimit, Type... types) {
    for (Type type : types) {
      assertThat(depthLimit.isHigherThan(type)).as("isHigherThan(%s)", type).isTrue();
    }
    for (Type reportType : from(VIEWS_TYPES).filter(not(in(asList(types))))) {
      assertThat(depthLimit.isHigherThan(reportType)).as("isHigherThan(%s)", reportType).isFalse();
    }
  }

  private void assertIsDeeperThanReportType(CrawlerDepthLimit depthLimit, Type... types) {
    for (Type type : types) {
      assertThat(depthLimit.isDeeperThan(type)).as("isDeeperThan(%s)", type).isTrue();
    }
    for (Type reportType : from(REPORT_TYPES).filter(not(in(asList(types))))) {
      assertThat(depthLimit.isDeeperThan(reportType)).as("isDeeperThan(%s)", reportType).isFalse();
    }
  }

  private void assertIsDeeperThanViewsType(CrawlerDepthLimit depthLimit, Type... types) {
    for (Type type : types) {
      assertThat(depthLimit.isDeeperThan(type)).as("isDeeperThan(%s)", type).isTrue();
    }
    for (Type reportType : from(VIEWS_TYPES).filter(not(in(asList(types))))) {
      assertThat(depthLimit.isDeeperThan(reportType)).as("isDeeperThan(%s)", reportType).isFalse();
    }
  }

  @Test
  @UseDataProvider("viewsTypes")
  public void reportMaxDepthThrowsIaeIfTypeIsViews(Type viewsType) {
    assertThatThrownBy(() -> CrawlerDepthLimit.reportMaxDepth(viewsType))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("A Report max depth must be a report type");
  }

  @Test
  @UseDataProvider("reportTypes")
  public void reportMaxDepthAcceptsTypeIfReportType(Type reportType) {
    CrawlerDepthLimit.reportMaxDepth(reportType);
  }

  @Test
  @UseDataProvider("reportTypes")
  public void withViewsMaxDepthThrowsIaeIfTypeIsReport(Type reportType) {
    assertThatThrownBy(() -> CrawlerDepthLimit.reportMaxDepth(reportType).withViewsMaxDepth(reportType))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("A Views max depth must be a views type");
  }

  @DataProvider
  public static Object[][] viewsTypes() {
    return from(VIEWS_TYPES).transform(new Function<Type, Object[]>() {
      @Nullable
      @Override
      public Object[] apply(Type input) {
        return new Object[] {input};
      }
    }).toArray(Object[].class);
  }

  @DataProvider
  public static Object[][] reportTypes() {
    return from(REPORT_TYPES).transform(new Function<Type, Object[]>() {
      @Nullable
      @Override
      public Object[] apply(Type input) {
        return new Object[] {input};
      }
    }).toArray(Object[].class);
  }
}
