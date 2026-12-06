<%@ include file="/WEB-INF/views/_head.jspf" %>
<div class="card"><h1>Digital Certificate Verification</h1>
<p>Institutions register certificates; anyone can check whether a file is genuine, revoked, altered or unregistered. The result is decided only by a SHA-256 hash comparison against the database.</p>
<a class="btn" href="${ctx}/verify">Verify a certificate</a> <a class="btn" href="${ctx}/login">Institution login</a></div>
<%@ include file="/WEB-INF/views/_foot.jspf" %>
