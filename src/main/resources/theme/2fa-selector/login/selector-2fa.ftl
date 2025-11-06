<#import "login.ftl" as layout>
<@layout.registrationLayout displayInfo=false; section>
    <#if section = "header">
        <h1>Choose 2FA (stub)</h1>
    <#elseif section = "form">
        <form action="${url.loginAction}" method="post">
            <button class="pf-c-button pf-m-primary" type="submit">Continue</button>
        </form>
    </#if>
</@layout.registrationLayout>