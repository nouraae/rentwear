<%--
    Document   : struk
    Author     : Tiara
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN STRUK (FR-12). "struk" = teks dari Transaksi.buatStruk(), dikirim PembayaranController. --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="riwayat"/></jsp:include>

<h1 class="h3 mb-3">Struk Transaksi</h1>
<pre class="struk"><%= Tampilan.h(request.getAttribute("struk")) %></pre>
<a class="btn btn-outline-secondary" href="<%= request.getContextPath() %>/riwayat">Kembali</a>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
