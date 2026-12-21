<%--
    Document   : login
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%-- HALAMAN MASUK (FR-02). Form dikirim ke POST /login (AuthController). --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="login"/></jsp:include>

<div class="card" style="max-width:420px;margin:0 auto">
    <h1 style="margin-top:0">Masuk</h1>

    <form method="post" action="<c:url value='/login'/>" class="bar" style="flex-direction:column;align-items:stretch">
        <label>Email<input type="email" name="email" required></label>
        <label>Kata sandi<input type="password" name="kataSandi" required></label>
        <button class="btn" type="submit">Masuk</button>
    </form>

    <p class="mut">Belum punya akun? <a href="<c:url value='/daftar'/>">Daftar</a></p>

    <%-- SEMENTARA: pintasan login tiruan. Hapus bersama DevController setelah login asli jadi. --%>
    <p class="mut">
        Sementara backend belum jadi, lihat tampilan lewat
        <a href="<c:url value='/dev/masuk/Pelanggan'/>">masuk sebagai Pelanggan</a> atau
        <a href="<c:url value='/dev/masuk/Admin'/>">masuk sebagai Admin</a>.
    </p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
