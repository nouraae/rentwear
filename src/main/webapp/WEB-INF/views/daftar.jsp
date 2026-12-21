<%--
    Document   : daftar
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%-- HALAMAN DAFTAR (FR-01). Form dikirim ke POST /daftar (AuthController). Sandi minimal 6 karakter. --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="daftar"/></jsp:include>

<div class="card" style="max-width:420px;margin:0 auto">
    <h1 style="margin-top:0">Daftar</h1>

    <form method="post" action="<c:url value='/daftar'/>" class="bar" style="flex-direction:column;align-items:stretch">
        <label>Nama lengkap<input name="nama" required></label>
        <label>Email<input type="email" name="email" required></label>
        <label>Nomor telepon<input name="noTelepon" required></label>
        <label>Kata sandi (min. 6 karakter)<input type="password" name="kataSandi" minlength="6" required></label>
        <button class="btn" type="submit">Daftar</button>
    </form>

    <p class="mut">Sudah punya akun? <a href="<c:url value='/login'/>">Masuk</a></p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
