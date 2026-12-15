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
package org.sonar.ce.task.projectanalysis.metric;

import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.Rule;
import org.junit.Test;
import org.sonar.api.utils.System2;
import org.sonar.db.DbClient;
import org.sonar.db.DbTester;
import org.sonar.db.metric.MetricDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MetricRepositoryImplIT {
  private static final String SOME_KEY = "some_key";
  private static final String SOME_UUID = "uuid";

  @Rule
  public DbTester dbTester = DbTester.create(System2.INSTANCE);

  private DbClient dbClient = dbTester.getDbClient();
  private MetricRepositoryImpl underTest = new MetricRepositoryImpl(dbClient);

  @Test
  public void getByKeyThrowsNpeIfArgIsNull() {
    assertThatThrownBy(() -> underTest.getByKey(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void getByKeyThrowsIseIfStartHasNotBeenCalled() {
    assertThatThrownBy(() -> underTest.getByKey(SOME_KEY))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Metric cache has not been initialized");
  }

  @Test
  public void getByKeyThrowsIseOfMetricDoesNotExist() {
    assertThatThrownBy(() -> {
      underTest.start();
      underTest.getByKey(SOME_KEY);
    })
      .isInstanceOf(IllegalStateException.class)
      .hasMessage(String.format("Metric with key '%s' does not exist", SOME_KEY));
  }

  @Test
  public void getByKeyThrowsIseOfMetricIsDisabled() {
    dbTester.measures().insertMetric(t -> t.setKey("complexity").setEnabled(false));

    underTest.start();

    assertThatThrownBy(() -> underTest.getByKey("complexity"))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage(String.format("Metric with key '%s' does not exist", "complexity"));
  }

  @Test
  public void getByKeyFindEnabledMetrics() {
    MetricDto ncloc = dbTester.measures().insertMetric(t -> t.setKey("ncloc").setEnabled(true));
    MetricDto coverage = dbTester.measures().insertMetric(t -> t.setKey("coverage").setEnabled(true));

    underTest.start();

    assertThat(underTest.getByKey("ncloc").getUuid()).isEqualTo(ncloc.getUuid());
    assertThat(underTest.getByKey("coverage").getUuid()).isEqualTo(coverage.getUuid());
  }

  @Test
  public void getOptionalByKeyThrowsNpeIfArgIsNull() {
    assertThatThrownBy(() -> underTest.getOptionalByKey(null))
      .isInstanceOf(NullPointerException.class);
  }

  @Test
  public void getOptionalByKeyThrowsIseIfStartHasNotBeenCalled() {
    assertThatThrownBy(() -> underTest.getOptionalByKey(SOME_KEY))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Metric cache has not been initialized");
  }

  @Test
  public void getOptionalByKeyWhenMetricDoesNotExistThenReturnsOptionalEmpty() {
    underTest.start();
    assertThat(underTest.getOptionalByKey(SOME_KEY)).isNotPresent();
  }

  @Test
  public void getOptionalByKeyWhenMetricIsDisabledThenReturnsOptionalEmpty() {
    dbTester.measures().insertMetric(t -> t.setKey("complexity").setEnabled(false));

    underTest.start();

    assertThat(underTest.getOptionalByKey("complexity")).isNotPresent();
  }

  @Test
  public void getOptionalByKeyFindEnabledMetrics() {
    MetricDto ncloc = dbTester.measures().insertMetric(t -> t.setKey("ncloc").setEnabled(true));
    MetricDto coverage = dbTester.measures().insertMetric(t -> t.setKey("coverage").setEnabled(true));

    underTest.start();

    assertThat(underTest.getOptionalByKey("ncloc").get().getUuid()).isEqualTo(ncloc.getUuid());
    assertThat(underTest.getOptionalByKey("coverage").get().getUuid()).isEqualTo(coverage.getUuid());
  }

  @Test
  public void getByIdThrowsIseIfStartHasNotBeenCalled() {
    assertThatThrownBy(() -> underTest.getByUuid(SOME_UUID))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Metric cache has not been initialized");
  }

  @Test
  public void getByIdThrowsIseOfMetricDoesNotExist() {
    underTest.start();

    assertThatThrownBy(() -> underTest.getByUuid(SOME_UUID))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage(String.format("Metric with uuid '%s' does not exist", SOME_UUID));
  }

  @Test
  public void getByIdThrowsIseOfMetricIsDisabled() {
    dbTester.measures().insertMetric(t -> t.setKey("complexity").setEnabled(false));

    underTest.start();

    assertThatThrownBy(() -> underTest.getByUuid(SOME_UUID))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage(String.format("Metric with uuid '%s' does not exist", SOME_UUID));
  }

  @Test
  public void getByIdFindEnabledMetrics() {
    MetricDto ncloc = dbTester.measures().insertMetric(t -> t.setKey("ncloc").setEnabled(true));
    MetricDto coverage = dbTester.measures().insertMetric(t -> t.setKey("coverage").setEnabled(true));

    underTest.start();

    assertThat(underTest.getByUuid(ncloc.getUuid()).getKey()).isEqualTo("ncloc");
    assertThat(underTest.getByUuid(coverage.getUuid()).getKey()).isEqualTo("coverage");
  }

  @Test
  public void getOptionalByIdThrowsIseIfStartHasNotBeenCalled() {
    assertThatThrownBy(() -> underTest.getOptionalByUuid(SOME_UUID))
      .isInstanceOf(IllegalStateException.class)
      .hasMessage("Metric cache has not been initialized");
  }

  @Test
  public void getOptionalByIdReturnsEmptyOfMetricDoesNotExist() {
    underTest.start();

    assertThat(underTest.getOptionalByUuid(SOME_UUID)).isEmpty();
  }

  @Test
  public void getOptionalByIdReturnsEmptyOfMetricIsDisabled() {
    dbTester.measures().insertMetric(t -> t.setKey("complexity").setEnabled(false));

    underTest.start();

    assertThat(underTest.getOptionalByUuid(SOME_UUID)).isEmpty();
  }

  @Test
  public void getOptionalByIdFindEnabledMetrics() {
    MetricDto ncloc = dbTester.measures().insertMetric(t -> t.setKey("ncloc").setEnabled(true));
    MetricDto coverage = dbTester.measures().insertMetric(t -> t.setKey("coverage").setEnabled(true));

    underTest.start();

    assertThat(underTest.getOptionalByUuid(ncloc.getUuid()).get().getKey()).isEqualTo("ncloc");
    assertThat(underTest.getOptionalByUuid(coverage.getUuid()).get().getKey()).isEqualTo("coverage");
  }

  @Test
  public void getAllMetrics() {
    List<MetricDto> enabledMetrics = IntStream.range(0, 1 + new Random().nextInt(12))
      .mapToObj(i -> dbTester.measures().insertMetric(t -> t.setKey("key_enabled_" + i).setEnabled(true)))
      .toList();
    IntStream.range(0, 1 + new Random().nextInt(12))
      .forEach(i -> dbTester.measures().insertMetric(t -> t.setKey("key_disabled_" + i).setEnabled(false)));

    underTest.start();
    assertThat(underTest.getAll())
      .extracting(Metric::getKey)
      .containsOnly(enabledMetrics.stream().map(MetricDto::getKey).toArray(String[]::new));
  }

  @Test
  public void getMetricsByTypeGivenRatingTypeReturnRatingMetrics() {
    List<MetricDto> enabledMetrics = IntStream.range(0, 1 + new Random().nextInt(12))
      .mapToObj(i -> dbTester.measures().insertMetric(t -> t.setKey("key_enabled_" + i).setEnabled(true).setValueType("RATING")))
      .toList();

    underTest.start();
    assertThat(underTest.getMetricsByType(Metric.MetricType.RATING))
      .extracting(Metric::getKey)
      .containsOnly(enabledMetrics.stream().map(MetricDto::getKey).toArray(String[]::new));
  }

  @Test
  public void getMetricsByTypeGivenRatingTypeAndWantedMilisecTypeReturnEmptyList() {
    IntStream.range(0, 1 + new Random().nextInt(12))
      .mapToObj(i -> dbTester.measures().insertMetric(t -> t.setKey("key_enabled_" + i).setEnabled(true).setValueType("RATING")))
      .toList();

    underTest.start();
    assertThat(underTest.getMetricsByType(Metric.MetricType.MILLISEC)).isEmpty();
  }

  @Test
  public void getMetricsByTypeGivenOnlyMilisecTypeAndWantedRatingMetricsReturnEmptyList() {
    IntStream.range(0, 1 + new Random().nextInt(12))
      .mapToObj(i -> dbTester.measures().insertMetric(t -> t.setKey("key_enabled_" + i).setEnabled(true).setValueType("MILISEC")));

    underTest.start();
    assertThat(underTest.getMetricsByType(Metric.MetricType.RATING)).isEmpty();
  }

  @Test
  public void getMetricsByTypeGivenMetricsAreNullThrowException() {
    assertThatThrownBy(() -> underTest.getMetricsByType(Metric.MetricType.RATING))
      .isInstanceOf(IllegalStateException.class);
  }

}
