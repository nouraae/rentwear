<%--
    Document   : dashboard
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%--
    HALAMAN ADMIN: PESANAN MASUK (FR-14) di alamat "/admin".
    Data dari AdminSewaController: "daftar" = semua pesanan.
    Aksi: "Serahkan" (status DIPESAN -> SEDANG_DISEWA) dan "Catat kembali" (SEDANG_DISEWA -> DIKEMBALIKAN).
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="admin"/></jsp:include>

<h1>Pesanan Masuk</h1>

<div class="card">
    <table>
        <tr><th>#</th><th>Pesanan</th><th>Periode</th><th>Status</th><th>Aksi</th></tr>

        <c:forEach var="s" items="${daftar}">
            <tr>
                <td>${s.id}</td>
                <td>
                    <c:forEach var="i" items="${s.items}">
                        <c:out value="${i.nama}"/> (<c:out value="${i.ukuran}"/>) x${i.jumlah}<br>
                    </c:forEach>
                </td>
                <td>${s.mulai} s.d. ${s.selesai}</td>
                <td><span class="tag warn"><c:out value="${s.statusLabel}"/></span></td>
                <td>
                    <%-- Pesanan sudah dibayar dan lunas: admin menyerahkan pakaian --%>
                    <c:if test="${s.status == 'DIPESAN'}">
                        <form method="post" action="<c:url value='/admin/sewa/${s.id}/serahkan'/>" style="display:inline">
                            <button class="btn sm" type="submit">Serahkan</button>
                        </form>
                    </c:if>

                    <%-- Pakaian sedang disewa: admin mencatat pengembalian beserta kondisinya --%>
                    <c:if test="${s.status == 'SEDANG_DISEWA'}">
                        <form method="post" action="<c:url value='/admin/sewa/${s.id}/kembali'/>" class="bar" style="margin:0">
                            <input type="date" name="tglKembali" required style="height:34px">
                            <select name="kondisi" style="height:34px">
                                <option value="BAIK">Baik</option>
                                <option value="RUSAK_RINGAN">Rusak ringan</option>
                                <option value="RUSAK_BERAT">Rusak berat</option>
                            </select>
                            <button class="btn sm" type="submit">Catat kembali</button>
                        </form>
                    </c:if>
                </td>
            </tr>
        </c:forEach>
    </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
