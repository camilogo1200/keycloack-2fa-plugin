<#import "template.ftl" as layout>
<@layout.registrationLayout displayInfo=false; section>
    <#if section == "header"><h1>${msg("errorTitle")! "Error"}</h1>
    <#elseif section == "form">
        <div class="pf-c-alert pf-m-danger" role="alert">
            <p>${message.summary! "An error occurred."}</p>
        </div>
        <a class="${properties.kcButtonClass!} ${properties.kcButtonPrimaryClass!}" href="${url.loginUrl}">
            ${msg("backToLogin")! "Back to login"}
        </a>
    </#if>
</@layout.registrationLayout>
