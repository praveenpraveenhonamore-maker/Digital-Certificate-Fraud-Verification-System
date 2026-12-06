<%@ include file="_head.jspf" %>
<div class="card"><h1>Login</h1>
<form method="post" action="${ctx}/login"><label>Email</label><input type="email" name="email" required>
<label>Password</label><input type="password" name="password" required><button type="submit">Login</button></form>
<p>New institution? <a href="${ctx}/register">Register</a></p></div>
<%@ include file="_foot.jspf" %>
