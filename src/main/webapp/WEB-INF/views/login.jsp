<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="login"/></jsp:include>
<div class="card" style="max-width:420px;margin:0 auto"><h1 style="margin-top:0">Masuk</h1>
<form method="post" action="<c:url value='/login'/>" class="bar" style="flex-direction:column;align-items:stretch">
  <label>Email<input type="email" name="email" required></label>
  <label>Kata sandi<input type="password" name="kataSandi" required></label>
  <button class="btn" type="submit">Masuk</button>
</form>
<p class="mut">Belum punya akun? <a href="<c:url value='/daftar'/>">Daftar</a></p>
<p class="mut">Sementara backend belum jadi, lihat tampilan lewat
  <a href="<c:url value='/dev/masuk/Pelanggan'/>">masuk sebagai Pelanggan</a> atau
  <a href="<c:url value='/dev/masuk/Admin'/>">masuk sebagai Admin</a> (hapus DevController nanti).</p></div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
