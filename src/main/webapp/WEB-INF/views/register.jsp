<%@ include file="_head.jspf" %>
<div class="card"><h1>Register institution</h1>
<form method="post" action="${ctx}/register"><label>Institution name</label><input name="name" required maxlength="100">
<label>Email</label><input type="email" name="email" required><label>Password (min 8 characters)</label><input type="password" name="password" required minlength="8">
<button type="submit">Register</button></form></div>
<%@ include file="_foot.jspf" %>
