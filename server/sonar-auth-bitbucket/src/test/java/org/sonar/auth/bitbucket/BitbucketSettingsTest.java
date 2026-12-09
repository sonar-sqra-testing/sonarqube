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
package org.sonar.auth.bitbucket;

import org.junit.Test;
import org.sonar.api.config.internal.MapSettings;

import static org.assertj.core.api.Assertions.assertThat;

public class BitbucketSettingsTest {

  private MapSettings settings = new MapSettings();

  private BitbucketSettings underTest = new BitbucketSettings(settings.asConfig());

  @Test
  public void isEnabled() {
    settings.setProperty("sonar.auth.bitbucket.clientId.secured", "id");
    settings.setProperty("sonar.auth.bitbucket.clientSecret.secured", "secret");

    settings.setProperty("sonar.auth.bitbucket.enabled", true);
    assertThat(underTest.isEnabled()).isTrue();

    settings.setProperty("sonar.auth.bitbucket.enabled", false);
    assertThat(underTest.isEnabled()).isFalse();
  }

  @Test
  public void isEnabledAlwaysReturnFalseWhenClientIdIsNull() {
    settings.setProperty("sonar.auth.bitbucket.enabled", true);
    settings.setProperty("sonar.auth.bitbucket.clientId.secured", (String) null);
    settings.setProperty("sonar.auth.bitbucket.clientSecret.secured", "secret");

    assertThat(underTest.isEnabled()).isFalse();
  }

  @Test
  public void isEnabledAlwaysReturnFalseWhenClientSecretIsNull() {
    settings.setProperty("sonar.auth.bitbucket.enabled", true);
    settings.setProperty("sonar.auth.bitbucket.clientId.secured", "id");
    settings.setProperty("sonar.auth.bitbucket.clientSecret.secured", (String) null);

    assertThat(underTest.isEnabled()).isFalse();
  }

  @Test
  public void returnClientId() {
    settings.setProperty("sonar.auth.bitbucket.clientId.secured", "id");
    assertThat(underTest.clientId()).isEqualTo("id");
  }

  @Test
  public void returnClientSecret() {
    settings.setProperty("sonar.auth.bitbucket.clientSecret.secured", "secret");
    assertThat(underTest.clientSecret()).isEqualTo("secret");
  }

  @Test
  public void allowUsersToSignUp() {
    settings.setProperty("sonar.auth.bitbucket.allowUsersToSignUp", "true");
    assertThat(underTest.allowUsersToSignUp()).isTrue();

    settings.setProperty("sonar.auth.bitbucket.allowUsersToSignUp", "false");
    assertThat(underTest.allowUsersToSignUp()).isFalse();
  }

  @Test
  public void defaultApiUrl() {
    assertThat(underTest.apiURL()).isEqualTo("https://api.bitbucket.org/");
  }

  @Test
  public void defaultWebUrl() {
    assertThat(underTest.webURL()).isEqualTo("https://bitbucket.org/");
  }

  @Test
  public void definitions() {
    assertThat(BitbucketSettings.definitions()).hasSize(5);
  }

}
