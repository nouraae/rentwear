<%--
    Document   : galat
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN GALAT. Ditampilkan PenangananError bila ada BisnisException / akses ditolak / data tidak ditemukan. --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value=""/></jsp:include>

<div class="card card-body mb-3">
    <h1 class="h3">Terjadi kesalahan</h1>
    <p><%= Tampilan.h(request.getAttribute("pesanGalat")) %></p>
    <a class="btn btn-primary" href="<%= request.getContextPath() %>/">Kembali ke katalog</a>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
