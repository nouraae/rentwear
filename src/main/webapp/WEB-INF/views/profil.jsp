<%--
    Document   : profil
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%-- HALAMAN PROFIL (FR-02, ubah profil). Form dikirim ke POST /profil (AuthController). --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="profil"/></jsp:include>

<div class="card" style="max-width:420px;margin:0 auto">
    <h1 style="margin-top:0">Profil</h1>

    <form method="post" action="<c:url value='/profil'/>" class="bar" style="flex-direction:column;align-items:stretch">
        <label>Nama<input name="nama" value="<c:out value='${sessionScope.nama}'/>" required></label>
        <label>Email<input value="(dari akun)" disabled></label>
        <label>Nomor telepon<input name="noTelepon" required></label>
        <button class="btn" type="submit">Simpan perubahan</button>
    </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
