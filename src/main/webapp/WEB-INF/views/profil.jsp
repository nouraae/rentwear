<%--
    Document   : profil
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN PROFIL (FR-02, ubah profil). Form dikirim ke POST /profil (AuthController). --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="profil"/></jsp:include>

<div class="card card-body" style="max-width:420px;margin:0 auto">
    <h1 class="h3 mb-3">Profil</h1>

    <form method="post" action="<%= request.getContextPath() %>/profil" class="bar d-flex flex-column gap-3">
        <label>Nama<input class="form-control" name="nama" value="<%= Tampilan.h(session.getAttribute("nama")) %>" required></label>
        <label>Email<input class="form-control" value="(dari akun)" disabled></label>
        <label>Nomor telepon<input class="form-control" name="noTelepon" required></label>
        <button class="btn btn-primary" type="submit">Simpan perubahan</button>
    </form>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
