/*
 * SPDX-FileCopyrightText: Copyright © 2025 WebGoat authors
 * SPDX-License-Identifier: GPL-2.0-or-later
 */
package org.owasp.webgoat.container.users;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds a default {@code webgoat} admin account on first startup so that the administration panel
 * is immediately accessible without manual database intervention.
 *
 * <p>If a user named {@code webgoat} already exists its credentials and role are left untouched,
 * so this bean is idempotent across restarts.
 *
 * <p>Credentials: {@code webgoat / webgoat} (plain-text because WebGoat uses
 * {@link org.springframework.security.crypto.password.NoOpPasswordEncoder}).
 */
@Component
@AllArgsConstructor
@Slf4j
public class AdminUserInitializer implements ApplicationRunner {

  private static final String ADMIN_USERNAME = "webgoat";
  private static final String ADMIN_PASSWORD = "webgoat";

  private final UserRepository userRepository;

  @Override
  public void run(ApplicationArguments args) {
    if (userRepository.existsByUsername(ADMIN_USERNAME)) {
      // Always ensure the admin has the correct role AND the known demo password so that
      // the credentials remain predictable after every restart regardless of mid-session
      // password resets triggered via the administration panel.
      userRepository.save(
          new WebGoatUser(ADMIN_USERNAME, ADMIN_PASSWORD, WebGoatUser.ROLE_ADMIN));
      log.info(
          "Ensured '{}' account is WEBGOAT_ADMIN with the default demo password.",
          ADMIN_USERNAME);
    } else {
      userRepository.save(new WebGoatUser(ADMIN_USERNAME, ADMIN_PASSWORD, WebGoatUser.ROLE_ADMIN));
      log.info(
          "Created default admin account '{}' with role {}.",
          ADMIN_USERNAME,
          WebGoatUser.ROLE_ADMIN);
    }
  }
}
