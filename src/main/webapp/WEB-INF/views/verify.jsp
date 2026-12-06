<%@ include file="_head.jspf" %>
<div class="card"><h1>Verify by file</h1>
<form method="post" action="${ctx}/verify" enctype="multipart/form-data">
<label>Certificate file (PDF, PNG or JPG, max 5 MB)</label><input type="file" name="file" accept=".pdf,.png,.jpg,.jpeg" required>
<label>Certificate ID (optional)</label><input name="certificateId" maxlength="40" placeholder="CERT-XXXXXXXXXXXX">
<button type="submit">Verify file</button></form></div>
<div class="card"><h1>Look up by certificate ID</h1><p>Shows the stored record only; the file is not checked.</p>
<form method="get" action="${ctx}/verify"><input name="id" maxlength="40" required placeholder="CERT-XXXXXXXXXXXX"><button type="submit">Look up</button></form></div>
<%@ include file="_foot.jspf" %>
