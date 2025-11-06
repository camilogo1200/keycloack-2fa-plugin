package com.getinsured.kc.plugin2fa;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

public class Selector2FAAuthenticator implements Authenticator {

  private static final Lock LOCK = new ReentrantLock();
  private static volatile Selector2FAAuthenticator authenticatorInstance;

  private Selector2FAAuthenticator() {
  }

  public static Selector2FAAuthenticator getInstance() {
    Selector2FAAuthenticator local = authenticatorInstance;
    if (local != null) {
      return local;
    }

    LOCK.lock();
    try {
      if (local == null) {
        authenticatorInstance = new Selector2FAAuthenticator();
      }
      local = authenticatorInstance;
    } finally {
      LOCK.unlock();
    }
    return local;
  }

  @Override
  public void authenticate(AuthenticationFlowContext context) {
    var challenge = context.form()
        .setAttribute("stub", true)
        .createForm("selector-2fa.ftl");
    context.challenge(challenge);
  }

  @Override
  public void action(AuthenticationFlowContext context) {
    context.success();
  }

  @Override
  public boolean requiresUser() {
    return true;
  }

  @Override
  public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
    return true;
  }

  @Override
  public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {

  }

  @Override
  public void close() {

  }
}
