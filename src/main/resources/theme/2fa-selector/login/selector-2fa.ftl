<#--&lt;#&ndash; Minimal view used by context.form().createForm("choose-2fa.ftl") &ndash;&gt;-->
<#--<#import "template.ftl" as layout>-->
<#--<@layout.registrationLayout displayInfo=false; section>-->
<#--    <#if section == "header">-->
<#--        <h1>Choose 2FA (stub)</h1>-->
<#--    <#elseif section == "form">-->
<#--        <form action="${url.loginAction}" method="post">-->
<#--            &lt;#&ndash; proving attribute injection works &ndash;&gt;-->
<#--            <#if stub?? && stub>-->
<#--                <p style="margin-bottom: .5rem;">This is the stub page rendered by your authenticator.</p>-->
<#--            </#if>-->
<#--            <button class="pf-c-button pf-m-primary" type="submit">Continue</button>-->
<#--        </form>-->
<#--    </#if>-->
<#--</@layout.registrationLayout>-->


<#-- Import base layout -->
<#import "template.ftl" as layout>

<@layout.registrationLayout displayInfo=false; section>
    <#if section == "header">
        <h1>${msg("chooseAuthenticator")! "Choose your second factor"}</h1>

    <#elseif section == "form">
        <form id="kc-2fa-choice" class="${properties.kcFormClass!}" action="${url.loginAction}" method="post">
            <div class="${properties.kcFormGroupClass!}">
                <div class="${properties.kcInputWrapperClass!}">
                    <#if totpAvailable?? && totpAvailable>
                        <button class="${properties.kcButtonClass!} ${properties.kcButtonPrimaryClass!}"
                                name="method" value="totp" type="submit">
                            ${msg("otp")! "Use TOTP"}
                        </button>
                    </#if>
                    <#if webauthnAvailable?? && webauthnAvailable>
                        <button class="${properties.kcButtonClass!} ${properties.kcButtonPrimaryClass!}"
                                name="method" value="webauthn" type="submit" style="margin-left: .5rem;">
                            ${msg("webauthn-login-title")! "Use WebAuthn"}
                        </button>
                    </#if>
                </div>
            </div>
        </form>

    <#elseif section == "info">
        <p>${msg("chooseAuthenticatorInfo")! "Select how you want to verify."}</p>
    </#if>
</@layout.registrationLayout>
