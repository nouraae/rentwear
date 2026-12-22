<%--
    Document   : login
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN MASUK (FR-02). Form dikirim ke POST /login (AuthController). --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="login"/></jsp:include>

<div class="card card-body" style="max-width:420px;margin:0 auto">
    <h1 class="h3 mb-3">Masuk</h1>

    <form method="post" action="<%= request.getContextPath() %>/login" class="bar d-flex flex-column gap-3">
        <label>Email<input class="form-control" type="email" name="email" required></label>
        <label>Kata sandi<input class="form-control" type="password" name="kataSandi" required></label>
        <button class="btn btn-primary" type="submit">Masuk</button>
    </form>

    <p class="text-muted small">Belum punya akun? <a href="<%= request.getContextPath() %>/daftar">Daftar</a></p>

    <%-- SEMENTARA: pintasan login tiruan. Hapus bersama DevController setelah login asli jadi. --%>
    <p class="text-muted small">
        Sementara backend belum jadi, lihat tampilan lewat
        <a href="<%= request.getContextPath() %>/dev/masuk?peran=Pelanggan">masuk sebagai Pelanggan</a> atau
        <a href="<%= request.getContextPath() %>/dev/masuk?peran=Admin">masuk sebagai Admin</a>.
    </p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
