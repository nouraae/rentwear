<%--
    Document   : riwayat
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%@taglib prefix="fn" uri="jakarta.tags.functions"%>
<%--
    HALAMAN RIWAYAT SEWA (FR-11) di alamat "/riwayat".
    Data dari SewaController: "daftar" = pesanan milik pelanggan yang login.
    Tiap pesanan menampilkan: status (garis langkah), isi, total, pembayaran, form bayar, tombol batal.
    Form bayar dikirim ke POST /sewa/{id}/bayar (PembayaranController), batal ke POST /sewa/{id}/batal.
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="riwayat"/></jsp:include>

<h1>Riwayat Sewa</h1>

<%-- Urutan status untuk garis langkah (status DIBATALKAN tidak punya garis langkah) --%>
<c:set var="langkah" value="${fn:split('MENUNGGU_PEMBAYARAN,DIPESAN,SEDANG_DISEWA,DIKEMBALIKAN', ',')}"/>
<c:set var="label"   value="${fn:split('Bayar,Dipesan,Disewa,Selesai', ',')}"/>

<c:forEach var="s" items="${daftar}">

    <%-- idx = posisi status pesanan ini di urutan langkah (-1 bila tidak ada) --%>
    <c:set var="idx" value="-1"/>
    <c:forEach var="l" items="${langkah}" varStatus="v">
        <c:if test="${l == s.status}"><c:set var="idx" value="${v.index}"/></c:if>
    </c:forEach>

    <div class="card">
        <%-- Judul + label status --%>
        <div class="row" style="justify-content:space-between">
            <b>Pesanan #${s.id}</b>
            <span class="tag ${s.status == 'DIKEMBALIKAN' ? 'ok' : s.status == 'DIBATALKAN' ? 'err' : 'warn'}">
                <c:out value="${s.statusLabel}"/>
            </span>
        </div>

        <%-- Garis langkah: langkah sebelum posisi sekarang = "done", langkah sekarang = "now" --%>
        <c:if test="${idx >= 0}">
            <ol class="steps">
                <c:forEach var="l" items="${label}" varStatus="v">
                    <li class="${v.index < idx ? 'done' : v.index == idx ? 'now' : ''}">${l}</li>
                </c:forEach>
            </ol>
        </c:if>

        <%-- Periode dan isi pesanan --%>
        <div class="mut">${s.mulai} s.d. ${s.selesai} (${s.durasi} hari)</div>
        <p>
            <c:forEach var="i" items="${s.items}">
                <c:out value="${i.nama}"/> (<c:out value="${i.ukuran}"/>) x${i.jumlah}<br>
            </c:forEach>
        </p>
        <div class="price">Total Rp<fmt:formatNumber value="${s.total}" pattern="#,##0"/></div>

        <%-- Info pembayaran (muncul bila sudah ada transaksi) + link struk --%>
        <c:if test="${not empty s.transaksi}">
            <div class="mut">
                Pembayaran: <c:out value="${s.transaksi.metode}"/> &middot;
                <span class="tag ${s.transaksi.status == 'LUNAS' ? 'ok' : 'warn'}"><c:out value="${s.transaksi.statusLabel}"/></span>
                <a class="btn sm sec" href="<c:url value='/transaksi/${s.transaksi.id}/struk'/>">Struk</a>
            </div>
        </c:if>

        <%-- Form bayar: hanya saat status MENUNGGU_PEMBAYARAN (FR-12) --%>
        <c:if test="${s.status == 'MENUNGGU_PEMBAYARAN'}">
            <form method="post" action="<c:url value='/sewa/${s.id}/bayar'/>" class="bar" style="margin-top:10px">
                <label>Metode
                    <select name="metode" class="metode">
                        <option value="DOMPET">Dompet digital</option>
                        <option value="TRANSFER">Transfer bank</option>
                    </select>
                </label>
                <label>Penyedia / bank<input name="penyedia" placeholder="GoPay / BCA"></label>
                <label>No. telepon / rekening<input name="noTelepon"></label>
                <label>Bukti transfer (nama berkas)<input name="buktiTransfer"></label>
                <button class="btn" type="submit">Bayar</button>
            </form>
        </c:if>

        <%-- Tombol batal: hanya bila pesanan masih boleh dibatalkan (FR-10) --%>
        <c:if test="${s.dapatDibatalkan}">
            <form method="post" action="<c:url value='/sewa/${s.id}/batal'/>" style="margin-top:8px">
                <button class="btn sm red" type="submit">Batalkan</button>
            </form>
        </c:if>
    </div>
</c:forEach>

<c:if test="${empty daftar}"><p class="mut">Belum ada riwayat sewa.</p></c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
