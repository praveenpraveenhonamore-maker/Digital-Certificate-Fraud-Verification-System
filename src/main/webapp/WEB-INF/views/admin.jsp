<%@ include file="_head.jspf" %>
<h1>Admin panel</h1>
<div class="stats"><div class="card stat"><b>${stats[0]}</b>Certificates</div><div class="card stat"><b>${stats[1]}</b>Verifications</div><div class="card stat"><b>${stats[2]}</b>Failed</div></div>
<h2>Institutions</h2><table><tr><th>Name</th><th>Email</th><th>Status</th></tr>
<c:forEach var="i" items="${institutions}"><tr><td><c:out value="${i.name}"/></td><td><c:out value="${i.email}"/></td><td>
<c:choose><c:when test="${i.approved}">Approved</c:when><c:otherwise><form method="post" action="${ctx}/admin" style="display:inline"><input type="hidden" name="id" value="${i.id}"><button style="margin:0;padding:4px 10px">Approve</button></form></c:otherwise></c:choose></td></tr></c:forEach></table>
<h2>Verification log</h2><table><tr><th>Time</th><th>Certificate</th><th>Result</th><th>AI notes</th></tr>
<c:forEach var="l" items="${logs}"><tr><td><c:out value="${l.created_at}"/></td><td><c:out value="${l.certificate_id}"/></td><td><c:out value="${l.result}"/></td><td><c:out value="${l.ai_notes}"/></td></tr></c:forEach></table>
<%@ include file="_foot.jspf" %>
