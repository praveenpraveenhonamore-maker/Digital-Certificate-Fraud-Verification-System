<%@ include file="_head.jspf" %>
<h1>Welcome, <c:out value="${sessionScope.user.name}"/></h1>
<div class="stats"><div class="card stat"><b>${stats[0]}</b>Certificates issued</div><div class="card stat"><b>${stats[1]}</b>Verifications</div><div class="card stat"><b>${stats[2]}</b>Failed attempts</div></div>
<a class="btn" href="${ctx}/institution/issue">Issue certificate</a> <a class="btn" href="${ctx}/institution/certificates">View certificates</a>
<%@ include file="_foot.jspf" %>
