<%@ include file="_head.jspf" %>
<h1>My certificates</h1>
<table><tr><th>ID</th><th>Student</th><th>Course</th><th>Grade</th><th>Date</th><th>Status</th><th>Actions</th></tr>
<c:forEach var="c" items="${certs}"><tr><td><c:out value="${c.certificateId}"/></td><td><c:out value="${c.studentName}"/> (<c:out value="${c.rollNo}"/>)</td>
<td><c:out value="${c.course}"/></td><td><c:out value="${c.grade}"/></td><td><c:out value="${c.issueDate}"/></td><td><c:out value="${c.status}"/></td>
<td><a href="${ctx}/institution/download?id=${c.certificateId}">File</a> | <a href="${ctx}/institution/download?id=${c.certificateId}&type=qr">QR</a>
<c:if test="${c.status == 'ACTIVE'}"><form method="post" action="${ctx}/institution/revoke" style="display:inline"><input type="hidden" name="certificateId" value="${c.certificateId}"><button class="danger" style="margin:0;padding:4px 10px">Revoke</button></form></c:if></td></tr></c:forEach></table>
<c:if test="${empty certs}"><p>No certificates issued yet.</p></c:if>
<%@ include file="_foot.jspf" %>
