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
package org.sonar.ce.configuration;

import java.util.Random;
import org.junit.Test;
import org.sonar.api.config.Configuration;
import org.sonar.api.config.internal.ConfigurationBridge;
import org.sonar.api.config.internal.MapSettings;
import org.sonar.api.utils.MessageException;

import static java.lang.Math.abs;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CeConfigurationImplTest {
  public static final ConfigurationBridge EMPTY_CONFIGURATION = new ConfigurationBridge(new MapSettings());

  private SimpleWorkerCountProvider workerCountProvider = new SimpleWorkerCountProvider();

  @Test
  public void getWorkerCountReturns1WhenThereIsNoWorkerCountProvider() {
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION).getWorkerCount()).isOne();
  }

  @Test
  public void getWorkerMaxCountReturns1WhenThereIsNoWorkerCountProvider() {
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION).getWorkerMaxCount()).isOne();
  }

  @Test
  public void getWorkerCountReturnsValueReturnedByWorkerCountProviderWhenAvailable() {
    int value = randomValidWorkerCount();
    workerCountProvider.set(value);

    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider).getWorkerCount()).isEqualTo(value);
  }

  @Test
  public void getWorkerMaxCountReturns10WhicheverTheValueReturnedByWorkerCountProvider() {
    int value = randomValidWorkerCount();
    workerCountProvider.set(value);

    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider).getWorkerMaxCount()).isEqualTo(10);
  }

  @Test
  public void constructorThrowsMessageExceptionWhenWorkerCountProviderReturns0() {
    workerCountProvider.set(0);

    assertThatThrownBy(() -> new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider))
      .isInstanceOf(MessageException.class)
      .hasMessage("Worker count '0' is invalid. " +
        "It must be an integer strictly greater than 0 and less or equal to 10");
  }

  @Test
  public void constructorThrowsMessageExceptionWhenWorkerCountProviderReturnsLessThan0() {
    int value = -1 - abs(new Random().nextInt());
    workerCountProvider.set(value);

    assertThatThrownBy(() -> new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider))
      .isInstanceOf(MessageException.class)
      .hasMessage("Worker count '" + value + "' is invalid. " +
        "It must be an integer strictly greater than 0 and less or equal to 10");
  }

  @Test
  public void constructorThrowsMessageExceptionWhenWorkerCountProviderReturnsMoreThen10() {
    int value = 10 + abs(new Random().nextInt());
    workerCountProvider.set(value);

    assertThatThrownBy(() ->  new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider))
      .isInstanceOf(MessageException.class)
      .hasMessage("Worker count '" + value + "' is invalid. " +
        "It must be an integer strictly greater than 0 and less or equal to 10");
  }

  @Test
  public void getQueuePollingDelayReturns2000ByDefault() {
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION).getQueuePollingDelay())
      .isEqualTo(2_000L);
  }

  @Test
  public void getQueuePollingDelayReturnsConfiguredValueWhenSet() {
    Configuration configuration = new ConfigurationBridge(new MapSettings()
      .setProperty(CeConfigurationImpl.PROPERTY_QUEUE_POLLING_DELAY, 100L));

    assertThat(new CeConfigurationImpl(configuration).getQueuePollingDelay())
      .isEqualTo(100L);
  }

  @Test
  public void getCleanCeTasksInitialDelayReturns0() {
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION).getCleanTasksInitialDelay())
      .isZero();
    workerCountProvider.set(1);
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider).getCleanTasksInitialDelay())
      .isZero();
  }

  @Test
  public void getCleanCeTasksDelayReturns120ByDefault() {
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION).getCleanTasksDelay())
      .isEqualTo(120L);
    workerCountProvider.set(1);
    assertThat(new CeConfigurationImpl(EMPTY_CONFIGURATION, workerCountProvider).getCleanTasksDelay())
      .isEqualTo(120L);
  }

  @Test
  public void getCleanCeTasksDelayReturnsConfiguredValueWhenSet() {
    Configuration configuration = new ConfigurationBridge(new MapSettings()
      .setProperty(CeConfigurationImpl.PROPERTY_CLEAN_TASKS_DELAY, 2L));

    assertThat(new CeConfigurationImpl(configuration).getCleanTasksDelay())
      .isEqualTo(2L);
  }

  private static final class SimpleWorkerCountProvider implements WorkerCountProvider {
    private int value = 0;

    void set(int value) {
      this.value = value;
    }

    @Override
    public int get() {
      return value;
    }
  }

  private static int randomValidWorkerCount() {
    return 1 + Math.abs(new Random().nextInt(10));
  }
}
