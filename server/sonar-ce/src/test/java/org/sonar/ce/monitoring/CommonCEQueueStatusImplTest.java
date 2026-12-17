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
package org.sonar.ce.monitoring;

import java.util.Optional;
import java.util.Random;
import org.junit.Test;
import org.sonar.db.DbClient;
import org.sonar.server.property.InternalProperties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

public abstract class CommonCEQueueStatusImplTest {
  private static final int SOME_RANDOM_MAX = 96535;
  private static final int SOME_PROCESSING_TIME = 8723;
  private DbClient dbClient;

  protected CommonCEQueueStatusImplTest(DbClient dbClient) {
    this.dbClient = dbClient;
  }

  public DbClient getDbClient() {
    return dbClient;
  }

  protected abstract CEQueueStatusImpl getUnderTest();

  @Test
  public void verifyJustCreatedInstanceMetrics() {
    assertThat(getUnderTest().getInProgressCount()).isZero();
    assertThat(getUnderTest().getErrorCount()).isZero();
    assertThat(getUnderTest().getSuccessCount()).isZero();
    assertThat(getUnderTest().getProcessingTime()).isZero();
  }

  @Test
  public void addInProgressIncreasesInProgress() {
    getUnderTest().addInProgress();

    assertThat(getUnderTest().getInProgressCount()).isOne();
    assertThat(getUnderTest().getErrorCount()).isZero();
    assertThat(getUnderTest().getSuccessCount()).isZero();
    assertThat(getUnderTest().getProcessingTime()).isZero();
  }

  @Test
  public void addInProgressAnyNumberOfCallChangeBy1PerCall() {
    int calls = new Random().nextInt(SOME_RANDOM_MAX);
    for (int i = 0; i < calls; i++) {
      getUnderTest().addInProgress();
    }

    assertThat(getUnderTest().getInProgressCount()).isEqualTo(calls);
    assertThat(getUnderTest().getProcessingTime()).isZero();
  }

  @Test
  public void addErrorThrowsIAEIfTimeIsLessThan0() {
    assertThatThrownBy(() -> getUnderTest().addError(-1))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Processing time can not be < 0");
  }

  @Test
  public void addErrorIncreasesErrorAndDecreasesInProgressBy1WithoutCheckOnInProgress() {
    getUnderTest().addError(SOME_PROCESSING_TIME);

    assertThat(getUnderTest().getInProgressCount()).isEqualTo(-1);
    assertThat(getUnderTest().getErrorCount()).isOne();
    assertThat(getUnderTest().getSuccessCount()).isZero();
    assertThat(getUnderTest().getProcessingTime()).isEqualTo(SOME_PROCESSING_TIME);
  }

  @Test
  public void addErrorAnyNumberOfCallChangeBy1PerCall() {
    int calls = new Random().nextInt(SOME_RANDOM_MAX);
    for (int i = 0; i < calls; i++) {
      getUnderTest().addError(1);
    }

    assertThat(getUnderTest().getErrorCount()).isEqualTo(calls);
    assertThat(getUnderTest().getInProgressCount()).isEqualTo(-calls);
    assertThat(getUnderTest().getProcessingTime()).isEqualTo(calls);
  }

  @Test
  public void addSuccessThrowsIAEIfTimeIsLessThan0() {
    assertThatThrownBy(() -> getUnderTest().addSuccess(-1))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Processing time can not be < 0");
  }

  @Test
  public void addSuccessIncreasesErrorAndDecreasesInProgressBy1WithoutCheckOnInProgress() {
    getUnderTest().addSuccess(SOME_PROCESSING_TIME);

    assertThat(getUnderTest().getInProgressCount()).isEqualTo(-1);
    assertThat(getUnderTest().getErrorCount()).isZero();
    assertThat(getUnderTest().getSuccessCount()).isOne();
    assertThat(getUnderTest().getProcessingTime()).isEqualTo(SOME_PROCESSING_TIME);
  }

  @Test
  public void addSuccessAnyNumberOfCallChangeBy1PerCall() {
    int calls = new Random().nextInt(SOME_RANDOM_MAX);
    for (int i = 0; i < calls; i++) {
      getUnderTest().addSuccess(1);
    }

    assertThat(getUnderTest().getSuccessCount()).isEqualTo(calls);
    assertThat(getUnderTest().getInProgressCount()).isEqualTo(-calls);
    assertThat(getUnderTest().getProcessingTime()).isEqualTo(calls);
  }

  @Test
  public void workersPauseIsLoadedFromDb() {
    when(dbClient.internalPropertiesDao().selectByKey(any(), eq(InternalProperties.COMPUTE_ENGINE_PAUSE))).thenReturn(Optional.of("true"));

    assertThat(getUnderTest().areWorkersPaused()).isTrue();
  }

  @Test
  public void workersPauseIsFalseByDefault() {
    assertThat(getUnderTest().areWorkersPaused()).isFalse();
  }
}
