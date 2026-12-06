<%@ include file="_head.jspf" %>
<c:if test="${not empty issued}"><div class="card"><h2>Certificate issued</h2>
<p>ID: <b><c:out value="${issued.certificateId}"/></b></p><p class="hash">SHA-256: <c:out value="${issued.sha256Hash}"/></p>
<img src="${ctx}/institution/download?id=${issued.certificateId}&type=qr" width="200" height="200" alt="QR code"><br>
<a class="btn" href="${ctx}/institution/download?id=${issued.certificateId}">Download original file</a>
<a class="btn" href="${ctx}/institution/download?id=${issued.certificateId}&type=qr">Download QR</a>
<p>The QR is a separate image. Distribute the original file unchanged: any edit or re-save changes its hash.</p></div></c:if>
<div class="card"><h1>Issue certificate</h1>
<form method="post" action="${ctx}/institution/issue" enctype="multipart/form-data">
<label>Certificate file (PDF, PNG or JPG, max 5 MB)</label><input type="file" name="file" accept=".pdf,.png,.jpg,.jpeg" required>
<label>Student name</label><input name="studentName" required maxlength="150" value="<c:out value='${form.studentName}'/>">
<label>Roll number</label><input name="rollNo" required maxlength="50" value="<c:out value='${form.rollNo}'/>">
<label>Course</label><input name="course" required maxlength="150" value="<c:out value='${form.course}'/>">
<label>Grade</label><input name="grade" required maxlength="30" value="<c:out value='${form.grade}'/>">
<label>Issue date</label><input type="date" name="issueDate" required value="<c:out value='${form.issueDate}'/>">
<button type="submit">Issue</button></form></div>
<%@ include file="_foot.jspf" %>
