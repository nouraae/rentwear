<%--
    Document   : kalender
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%--
    HALAMAN ADMIN: STOK & KALENDER (FR-07) di alamat "/admin/kalender/{idProduk}".
    Data dari AdminStokController: "p" = produk, "jadwal" = reservasi produk ini.
    Form stok dikirim ke POST /admin/kalender/{id}/stok dengan aksi: tambah | kurangi | rusak.
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="produk"/></jsp:include>

<h1>Stok &amp; Kalender: <c:out value="${p.nama}"/></h1>

<%-- 1. Stok per ukuran, tiap baris punya form ubah stok --%>
<div class="card">
    <h3 style="margin-top:0">Stok per ukuran</h3>
    <table>
        <tr><th>Ukuran</th><th>Tersedia</th><th>Ubah</th></tr>

        <c:forEach var="s" items="${p.stok}">
            <tr>
                <td><c:out value="${s.ukuran}"/></td>
                <td>${s.tersedia}</td>
                <td>
                    <form method="post" action="<c:url value='/admin/kalender/${p.id}/stok'/>" class="bar" style="margin:0">
                        <input type="hidden" name="ukuran" value="<c:out value='${s.ukuran}'/>">
                        <input type="number" name="jumlah" min="1" value="1" style="width:80px;height:34px">
                        <select name="aksi" style="height:34px">
                            <option value="tambah">Tambah stok</option>
                            <option value="kurangi">Kurangi stok</option>
                            <option value="rusak">Tandai rusak</option>
                        </select>
                        <button class="btn sm" type="submit">Terapkan</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
    </table>
</div>

<%-- 2. Kalender pemakaian: kapan produk ini sudah dipesan --%>
<div class="card">
    <h3 style="margin-top:0">Kalender pemakaian</h3>
    <table>
        <tr><th>Ukuran</th><th>Jumlah</th><th>Mulai</th><th>Selesai</th></tr>
        <c:forEach var="j" items="${jadwal}">
            <tr><td>${j.ukuran}</td><td>${j.jumlah}</td><td>${j.mulai}</td><td>${j.selesai}</td></tr>
        </c:forEach>
    </table>
    <c:if test="${empty jadwal}"><p class="mut">Belum ada reservasi.</p></c:if>
</div>

<a class="btn sec" href="<c:url value='/admin/produk'/>">Kembali</a>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
