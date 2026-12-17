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
package org.sonar.ce.task.projectexport.rule;

import java.util.Collection;
import java.util.Random;
import org.junit.Test;
import org.sonar.api.rule.RuleKey;
import org.sonar.core.util.Uuids;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class RuleRepositoryImplTest {
  private static final String SOME_UUID = "uuid-846";
  private static final String SOME_REPOSITORY = "rep";
  private static final String SOME_RULE_KEY = "key";
  private static final Rule SOME_RULE = new Rule("uuid-1", SOME_REPOSITORY, SOME_RULE_KEY);


  private Random random = new Random();

  private RuleRepositoryImpl underTest = new RuleRepositoryImpl();

  @Test
  public void registerThrowsNpeIfRuleKeyIsNull() {
    assertThatThrownBy(() -> underTest.register(SOME_UUID, null))
      .isInstanceOf(NullPointerException.class)
      .hasMessage("ruleKey can not be null");
  }

  @Test
  public void registerDoesNotEnforceSomeRuleKeyIsRegisteredUnderASingleId() {
    underTest.register(SOME_UUID, RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY));
    for (int i = 0; i < someRandomInt(); i++) {
      Rule otherRule = underTest.register(Integer.toString(i), RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY));
      assertThat(otherRule.ref()).isEqualTo(Integer.toString(i));
      assertThat(otherRule.repository()).isEqualTo(SOME_REPOSITORY);
      assertThat(otherRule.key()).isEqualTo(SOME_RULE_KEY);
    }
  }

  @Test
  public void registerFailsIaeIfRuleKeyIsNotTheSameRepositoryForASpecificRef() {
    underTest.register(SOME_UUID, RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY));

    assertThatThrownBy(() -> underTest.register(SOME_UUID, RuleKey.of("other repo", SOME_RULE_KEY)))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Specified RuleKey 'other repo:key' is not equal to the one already registered in repository for ref " + SOME_UUID + ": 'rep:key'");
  }

  @Test
  public void registerFailsIaeIfRuleKeyIsNotTheSameKeyForASpecificRef() {
    underTest.register(SOME_UUID, RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY));

    assertThatThrownBy(() -> underTest.register(SOME_UUID, RuleKey.of(SOME_REPOSITORY, "other key")))
      .isInstanceOf(IllegalArgumentException.class)
      .hasMessage("Specified RuleKey 'rep:other key' is not equal to the one already registered in repository for ref " + SOME_UUID + ": 'rep:key'");
  }

  @Test
  public void registerReturnsTheSameObjectForEveryCallWithEqualsRuleKeyObjects() {
    Rule rule = underTest.register(SOME_UUID, RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY));
    for (int i = 0; i < someRandomInt(); i++) {
      assertThat(underTest.register(Uuids.createFast(), RuleKey.of(SOME_REPOSITORY, SOME_RULE_KEY)).ref()).isNotEqualTo(rule.ref());
    }
  }

  @Test
  public void registerReturnsRuleObjectCreatedFromArguments() {
    for (int i = 0; i < someRandomInt(); i++) {
      String repository = SOME_REPOSITORY + i;
      String ruleKey = String.valueOf(i);
      Rule rule = underTest.register(Integer.toString(i), RuleKey.of(repository, ruleKey));
      assertThat(rule.ref()).isEqualTo(Integer.toString(i));
      assertThat(rule.repository()).isEqualTo(repository);
      assertThat(rule.key()).isEqualTo(ruleKey);
    }
  }

  @Test
  public void getAllReturnsImmutableEmptyCollectionWhenRegisterWasNeverCalled() {
    Collection<Rule> all = underTest.getAll();
    assertThat(all).isEmpty();

    assertThatThrownBy(() -> all.add(SOME_RULE))
      .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  public void getAllReturnsImmutableCollectionWithOneRuleForEachDistinctRuleKey() {
    int size = someRandomInt();
    String[] repositories = new String[size];
    String[] keys = new String[size];
    for (int i = 0; i < size; i++) {
      String key = "key_" + i;
      String repository = "repo_" + i;
      underTest.register(Uuids.createFast(), RuleKey.of(repository, key));
      repositories[i] = repository;
      keys[i] = key;
    }

    Collection<Rule> all = underTest.getAll();

    assertThat(all).extracting(Rule::repository).containsOnly(repositories);
    assertThat(all).extracting(Rule::key).containsOnly(keys);

    assertThatThrownBy(() -> all.add(SOME_RULE))
      .isInstanceOf(UnsupportedOperationException.class);
  }

  private int someRandomInt() {
    return 50 + Math.abs(random.nextInt(500));
  }
}
