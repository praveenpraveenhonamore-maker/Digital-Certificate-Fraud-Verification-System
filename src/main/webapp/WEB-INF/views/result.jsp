<%@ include file="_head.jspf" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<div class="banner ${result}"><c:out value="${fn:replace(result, '_', ' ')}"/></div>
<div class="card"><p><c:out value="${message}"/></p>
<c:if test="${not fileChecked}"><p><b>File not checked.</b> Only the stored record is shown.</p></c:if>
<c:if test="${fileChecked}"><p class="hash">Uploaded file SHA-256: <c:out value="${hash}"/></p></c:if></div>
<c:if test="${not empty record}"><div class="card"><h2>Registered record</h2><table>
<tr><th>Certificate ID</th><td><c:out value="${record.certificateId}"/></td></tr>
<tr><th>Student</th><td><c:out value="${record.studentName}"/></td></tr><tr><th>Roll no.</th><td><c:out value="${record.rollNo}"/></td></tr>
<tr><th>Course</th><td><c:out value="${record.course}"/></td></tr><tr><th>Grade</th><td><c:out value="${record.grade}"/></td></tr>
<tr><th>Issue date</th><td><c:out value="${record.issueDate}"/></td></tr><tr><th>Issued by</th><td><c:out value="${record.institutionName}"/></td></tr>
<tr><th>Status</th><td><c:out value="${record.status}"/></td></tr></table></div></c:if>
<c:if test="${not empty ai}"><div class="card"><h2>AI notes (advisory only)</h2>
<p>These notes come from an AI reading of the file's visible text. They do not affect the result above.</p>
<c:forEach var="d" items="${ai.differences}"><p>&bull; <c:out value="${d}"/></p></c:forEach>
<p><c:out value="${ai.notes}"/></p></div></c:if>
<c:if test="${not fileChecked and result != 'NOT_FOUND'}"><div class="card"><h2>Check the file itself</h2>
<form method="post" action="${ctx}/verify" enctype="multipart/form-data"><input type="hidden" name="certificateId" value="<c:out value='${lookupId}'/>">
<input type="file" name="file" accept=".pdf,.png,.jpg,.jpeg" required><button type="submit">Verify file</button></form></div></c:if>
<a class="btn" href="${ctx}/verify">Verify another</a>
<%@ include file="_foot.jspf" %>
