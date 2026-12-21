<%--
    Document   : transaksi
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%--
    HALAMAN ADMIN: VERIFIKASI TRANSAKSI (FR-13) di alamat "/admin/transaksi".
    Data dari AdminTransaksiController: "daftar" = semua transaksi.
    Tombol Setujui/Tolak dikirim ke POST /admin/transaksi/{id}/verifikasi dengan setuju=true/false.
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="transaksi"/></jsp:include>

<h1>Verifikasi Transaksi</h1>

<div class="card">
    <table>
        <tr><th>#</th><th>Pesanan</th><th>Pelanggan</th><th>Metode</th><th>Total</th><th>Status</th><th>Aksi</th></tr>

        <c:forEach var="t" items="${daftar}">
            <tr>
                <td>${t.id}</td>
                <td>#${t.idSewa}</td>
                <td><c:out value="${t.pelanggan}"/></td>
                <td><c:out value="${t.metode}"/></td>
                <td>Rp<fmt:formatNumber value="${t.total}" pattern="#,##0"/></td>
                <td><span class="tag warn"><c:out value="${t.statusLabel}"/></span></td>
                <td>
                    <%-- Tombol hanya muncul bila transaksi menunggu verifikasi --%>
                    <c:if test="${t.status == 'MENUNGGU_VERIFIKASI'}">
                        <form method="post" action="<c:url value='/admin/transaksi/${t.id}/verifikasi'/>" style="display:inline">
                            <input type="hidden" name="setuju" value="true">
                            <button class="btn sm" type="submit">Setujui</button>
                        </form>
                        <form method="post" action="<c:url value='/admin/transaksi/${t.id}/verifikasi'/>" style="display:inline">
                            <input type="hidden" name="setuju" value="false">
                            <button class="btn sm red" type="submit">Tolak</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>

    <c:if test="${empty daftar}"><p class="mut">Belum ada transaksi.</p></c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
