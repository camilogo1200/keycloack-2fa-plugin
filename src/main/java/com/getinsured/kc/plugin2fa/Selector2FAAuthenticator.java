package com.getinsured.kc.plugin2fa;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.SubjectCredentialManager;
import org.keycloak.models.UserModel;
import org.keycloak.models.UserProvider;
import org.keycloak.models.credential.OTPCredentialModel;
import org.keycloak.models.credential.WebAuthnCredentialModel;

public class Selector2FAAuthenticator implements Authenticator {

  private static final String OTP_PROVIDER_ID = "auth-otp-form";
  private static final String WEBAUTHN_PROVIDER_ID = "webauthn-authenticator";
  private static final String USER_ATTR = "authentication-attribute"; //maybe from env vars?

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

    //    Response challenge = context.form()
    //        .setAttribute("stub", true)
    //        .createForm("selector-2fa.ftl");
    //    context.challenge(challenge);

    var user = context.getUser();
    if (user == null) {
      context.attempted();
      return;
    }

    // Gate: only act if user attribute is present and truthy
    if (!hasAuthAttribute(user)) {
      context.success(); // skip our page
      return;
    }

    // Compute availability for this realm/user
    var avail = computeAvailability(context, user);

    // If nothing available, skip
    //    if (!avail.totp && !avail.webauthn) {
    //      context.success();
    //      return;
    //    }

    //just on debug for testing
    avail.totp = true;
    avail.webauthn = true;

    // Render choice
    context.form()
        .setAttribute("totpAvailable", avail.totp)
        .setAttribute("webauthnAvailable", avail.webauthn);

    context.challenge(
        context.form().createForm("selector-2fa.ftl") // resolved from theme-resources in JAR
    );
  }

  private boolean hasAuthAttribute(UserModel user) {
    String v = user.getFirstAttribute(USER_ATTR);
    if (v == null) {
      return false;
    }
    v = v.trim().toLowerCase();
    return !(v.isEmpty() || "false".equals(v) || "0".equals(v) || "no".equals(v));
  }

  private static class Availability {
    boolean totp;
    boolean webauthn;
  }

  /**
   * Primary, compile-safe check for what to show on the page.
   */
  private Availability computeAvailability(AuthenticationFlowContext ctx, UserModel user) {
    var realm = ctx.getRealm().getId();
    var session = ctx.getSession();
    UserProvider userProvider = ctx.getSession().users();
    SubjectCredentialManager cm = user.credentialManager();

    boolean hasOtp = cm.isConfiguredFor(OTPCredentialModel.TYPE); // "otp"
    boolean hasWebAuthn = cm.isConfiguredFor(WebAuthnCredentialModel.TYPE_TWOFACTOR) // "webauthn"
        || cm.isConfiguredFor(WebAuthnCredentialModel.TYPE_PASSWORDLESS); // "webauthn-passwordless"

    // Flow-side (optional): check if the execution is present/enabled in the active Browser flow.
    boolean otpInFlow = isExecutionEnabledInBrowserFlow(ctx, OTP_PROVIDER_ID);
    boolean webauthnInFlow = isExecutionEnabledInBrowserFlow(ctx, WEBAUTHN_PROVIDER_ID);

    var out = new Availability();
    // Show if user already has the credential OR the execution exists in the flow
    out.totp = hasOtp || otpInFlow;
    out.webauthn = hasWebAuthn || webauthnInFlow;
    return out;
  }

  private boolean isExecutionEnabledInBrowserFlow(AuthenticationFlowContext ctx, String providerId) {
    try {
      var realm = ctx.getRealm();
      var browser = realm.getBrowserFlow();
      if (browser == null) {
        return true;
      }

      // Check direct executions under Browser…
      var direct = realm.getAuthenticationExecutionsStream(browser.getId());
      boolean foundDirect = direct != null && direct.anyMatch(ex ->
          providerId.equals(ex.getAuthenticator()) &&
              ex.getRequirement() != AuthenticationExecutionModel.Requirement.DISABLED
      );
      if (foundDirect) {
        return true;
      }

      //check inside child subflows (e.g., "forms" subflow).
      var children = realm.getAuthenticationExecutionsStream(browser.getId());
      if (children == null) {
        return true;
      }
      return children.anyMatch(ex -> {
        if (ex.isAuthenticatorFlow()) {
          var sub = realm.getAuthenticationExecutionsStream(ex.getFlowId());
          return sub != null && sub.anyMatch(subEx ->
              providerId.equals(subEx.getAuthenticator()) &&
                  subEx.getRequirement() != AuthenticationExecutionModel.Requirement.DISABLED
          );
        }
        return false;
      });
    } catch (Throwable t) {
      return true;
    }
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
