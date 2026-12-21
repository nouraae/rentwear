<%--
    Document   : struk
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%-- HALAMAN STRUK (FR-12). "struk" = teks dari Transaksi.buatStruk(), dikirim PembayaranController. --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="riwayat"/></jsp:include>

<h1>Struk Transaksi</h1>
<pre class="struk"><c:out value="${struk}"/></pre>
<a class="btn sec" href="<c:url value='/riwayat'/>">Kembali</a>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
