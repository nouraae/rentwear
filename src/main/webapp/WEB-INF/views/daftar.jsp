<%--
    Document   : daftar
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN DAFTAR (FR-01). Form dikirim ke POST /daftar (AuthController). Sandi minimal 6 karakter. --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="daftar"/></jsp:include>

<div class="card card-body" style="max-width:420px;margin:0 auto">
    <h1 class="h3 mb-3">Daftar</h1>

    <form method="post" action="<%= request.getContextPath() %>/daftar" class="bar d-flex flex-column gap-3">
        <label>Nama lengkap<input class="form-control" name="nama" required></label>
        <label>Email<input class="form-control" type="email" name="email" required></label>
        <label>Nomor telepon<input class="form-control" name="noTelepon" required></label>
        <label>Kata sandi (min. 6 karakter)<input class="form-control" type="password" name="kataSandi" minlength="6" required></label>
        <button class="btn btn-primary" type="submit">Daftar</button>
    </form>

    <p class="text-muted small">Sudah punya akun? <a href="<%= request.getContextPath() %>/login">Masuk</a></p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
