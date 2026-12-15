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
import static org.sonar.ce.task.projectanalysis.component.Component.Type.PROJECT_VIEW;
import static org.sonar.ce.task.projectanalysis.component.Component.Type.SUBVIEW;
import static org.sonar.ce.task.projectanalysis.component.Component.Type.VIEW;
import static org.sonar.ce.task.projectanalysis.component.ComponentVisitor.Order.PRE_ORDER;

public class ViewsPreOrderDepthTraversalTypeAwareCrawlerTest {

  private static final Component PROJECT_VIEW_5 = component(PROJECT_VIEW, 5);
  private static final Component PROJECT_VIEW_6 = component(PROJECT_VIEW, 6);
  private static final Component SUBVIEW_4 = component(SUBVIEW, 4, PROJECT_VIEW_5, PROJECT_VIEW_6);
  private static final Component SUBVIEW_3 = component(SUBVIEW, 3, SUBVIEW_4);
  private static final Component SUBVIEW_2 = component(SUBVIEW, 2, SUBVIEW_3);
  private static final Component COMPONENT_TREE = component(VIEW, 1, SUBVIEW_2);

  private final CallRecorderTypeAwareVisitor viewVisitor = new CallRecorderTypeAwareVisitor(CrawlerDepthLimit.VIEW, PRE_ORDER);
  private final CallRecorderTypeAwareVisitor subViewVisitor = new CallRecorderTypeAwareVisitor(CrawlerDepthLimit.SUBVIEW, PRE_ORDER);
  private final CallRecorderTypeAwareVisitor projectViewVisitor = new CallRecorderTypeAwareVisitor(CrawlerDepthLimit.PROJECT_VIEW, PRE_ORDER);

  private final DepthTraversalTypeAwareCrawler viewCrawler = new DepthTraversalTypeAwareCrawler(viewVisitor);
  private final DepthTraversalTypeAwareCrawler subViewCrawler = new DepthTraversalTypeAwareCrawler(subViewVisitor);
  private final DepthTraversalTypeAwareCrawler projectViewCrawler = new DepthTraversalTypeAwareCrawler(projectViewVisitor);

  @Test
  public void visitNullComponentThrowsNPE() {
    assertThatThrownBy(() -> projectViewCrawler.visit(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void visitProjectViewWithDepthPROJECTVIEWCallsVisitProjectView() {
    Component component = component(PROJECT_VIEW, 1);
    projectViewCrawler.visit(component);

    assertThat(projectViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitProjectView", component));
  }

  @Test
  public void visitSubViewWithDepthPROJECTVIEWCallsVisitSubView() {
    Component component = component(SUBVIEW, 1);
    projectViewCrawler.visit(component);

    assertThat(projectViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitSubView", component));
  }

  @Test
  public void visitViewWithDepthPROJECTVIEWCallsVisitView() {
    Component component = component(VIEW, 1);
    projectViewCrawler.visit(component);

    assertThat(projectViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitView", component));
  }

  @Test
  public void visitProjectViewWithDepthSUBVIEWDoesNotCallVisitProjectViewNorVisitAny() {
    Component component = component(PROJECT_VIEW, 1);
    subViewCrawler.visit(component);

    assertThat(subViewVisitor.callsRecords).isEmpty();
  }

  @Test
  public void visitSubViewWithDepthSUBVIEWCallsVisitSubView() {
    Component component = component(SUBVIEW, 1);
    subViewCrawler.visit(component);

    assertThat(subViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitSubView", component));
  }

  @Test
  public void visitViewWithDepthSUBVIEWCallsVisitView() {
    Component component = component(VIEW, 1);
    subViewCrawler.visit(component);

    assertThat(subViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitView", component));
  }

  @Test
  public void visitProjectViewWithDepthVIEWDoesNotCallVisitProjectViewNorVisitAny() {
    Component component = component(PROJECT_VIEW, 1);
    viewCrawler.visit(component);

    assertThat(viewVisitor.callsRecords).isEmpty();
  }

  @Test
  public void visitSubViewWithDepthVIEWDoesNotCallVisitSubViewNorVisitAny() {
    Component component = component(SUBVIEW, 1);
    viewCrawler.visit(component);

    assertThat(viewVisitor.callsRecords).isEmpty();
  }

  @Test
  public void visitViewWithDepthVIEWCallsVisitViewNorVisitAny() {
    Component component = component(VIEW, 1);
    viewCrawler.visit(component);

    assertThat(viewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", component),
      viewsCallRecord("visitView", component));
  }

  @Test
  public void verifyVisitCallWhenVisitTreeWithDepthPROJECTVIEW() {
    projectViewCrawler.visit(COMPONENT_TREE);

    assertThat(projectViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", COMPONENT_TREE),
      viewsCallRecord("visitView", COMPONENT_TREE),
      viewsCallRecord("visitAny", SUBVIEW_2),
      viewsCallRecord("visitSubView", SUBVIEW_2),
      viewsCallRecord("visitAny", SUBVIEW_3),
      viewsCallRecord("visitSubView", SUBVIEW_3),
      viewsCallRecord("visitAny", SUBVIEW_4),
      viewsCallRecord("visitSubView", SUBVIEW_4),
      viewsCallRecord("visitAny", PROJECT_VIEW_5),
      viewsCallRecord("visitProjectView", PROJECT_VIEW_5),
      viewsCallRecord("visitAny", PROJECT_VIEW_6),
      viewsCallRecord("visitProjectView", PROJECT_VIEW_6));
  }

  @Test
  public void verifyVisitCallWhenVisitTreeWithDepthSUBVIEW() {
    subViewCrawler.visit(COMPONENT_TREE);

    assertThat(subViewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", COMPONENT_TREE),
      viewsCallRecord("visitView", COMPONENT_TREE),
      viewsCallRecord("visitAny", SUBVIEW_2),
      viewsCallRecord("visitSubView", SUBVIEW_2),
      viewsCallRecord("visitAny", SUBVIEW_3),
      viewsCallRecord("visitSubView", SUBVIEW_3),
      viewsCallRecord("visitAny", SUBVIEW_4),
      viewsCallRecord("visitSubView", SUBVIEW_4));
  }

  @Test
  public void verifyVisitCallWhenVisitTreeWithDepthVIEW() {
    viewCrawler.visit(COMPONENT_TREE);

    assertThat(viewVisitor.callsRecords).containsExactly(
      viewsCallRecord("visitAny", COMPONENT_TREE),
      viewsCallRecord("visitView", COMPONENT_TREE));
  }

  private static Component component(final Component.Type type, final int ref, final Component... children) {
    return ViewsComponent.builder(type, ref).addChildren(children).build();
  }

  private static CallRecord viewsCallRecord(String methodName, Component component) {
    return CallRecord.viewsCallRecord(methodName, component.getKey());
  }

}
