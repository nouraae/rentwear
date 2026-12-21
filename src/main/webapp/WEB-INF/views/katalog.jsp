<%--
    Document   : katalog
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%--
    HALAMAN KATALOG (FR-05) di alamat "/".
    Data dari KatalogController: "produk" = daftar pakaian (sudah difilter).
    Filter dikirim lewat GET, nilainya dibaca lagi lewat ${param.xxx} agar pilihan tetap terlihat.
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="katalog"/></jsp:include>

<%-- 1. Banner atas --%>
<section class="hero">
    <div class="hero-t">
        <span class="pill-y"><span class="ms">auto_awesome</span>Cek jadwal &amp; cocokkan ukuran otomatis</span>
        <h1>Tampil Memukau Tanpa Harus Beli Baru</h1>
        <p>Pilih gaun pesta, jas formal, atau pakaian adat. Pastikan stok tersedia di tanggal acaramu dan pas dengan ukuran tubuhmu sebelum memesan.</p>
        <div class="hero-a">
            <a class="btn y" href="#hasil">Jelajahi katalog <span class="ms">arrow_downward</span></a>
            <c:if test="${sessionScope.peran == 'Pelanggan'}">
                <a class="btn w" href="<c:url value='/ukuran'/>"><span class="ms">straighten</span>Hitung ukuran tubuh</a>
            </c:if>
        </div>
    </div>
    <div class="hero-i"><img src="<c:url value='/img/butik.png'/>" alt="Koleksi gaun, jas, dan kebaya RentWear"></div>
</section>

<%-- 2. Form cari, filter, dan urut --%>
<form class="card bar filter" method="get" action="<c:url value='/'/>">
    <label>Cari
        <input name="q" value="<c:out value='${param.q}'/>" placeholder="nama / kategori / warna">
    </label>

    <label>Jenis
        <select name="kategori">
            <option value="">Semua</option>
            <option value="GAUN"      ${param.kategori == 'GAUN' ? 'selected' : ''}>Gaun</option>
            <option value="JAS"       ${param.kategori == 'JAS' ? 'selected' : ''}>Jas</option>
            <option value="ADAT"      ${param.kategori == 'ADAT' ? 'selected' : ''}>Pakaian Adat</option>
            <option value="AKSESORIS" ${param.kategori == 'AKSESORIS' ? 'selected' : ''}>Aksesoris</option>
        </select>
    </label>

    <label>Ukuran
        <select name="ukuran">
            <option value="">Semua</option>
            <c:forEach var="u" items="S,M,L,XL"><option ${param.ukuran == u ? 'selected' : ''}>${u}</option></c:forEach>
        </select>
    </label>

    <label>Harga maks/hari
        <input name="hargaMaks" type="number" min="0" step="10000" value="<c:out value='${param.hargaMaks}'/>" style="width:130px">
    </label>

    <label>Urutkan
        <select name="urut">
            <option value="">-</option>
            <option value="naik"  ${param.urut == 'naik' ? 'selected' : ''}>Harga termurah</option>
            <option value="turun" ${param.urut == 'turun' ? 'selected' : ''}>Harga termahal</option>
        </select>
    </label>

    <%-- Filter "sesuai ukuran saya" hanya untuk Pelanggan yang login (FR-09) --%>
    <c:if test="${sessionScope.peran == 'Pelanggan'}">
        <label style="flex-direction:row;align-items:center;gap:6px">
            <input type="checkbox" name="sesuai" value="true" ${param.sesuai == 'true' ? 'checked' : ''}> Sesuai ukuran saya
        </label>
    </c:if>

    <button class="btn" type="submit">Terapkan</button>
</form>

<%-- 3. Daftar pakaian: satu kartu per produk --%>
<div id="hasil" class="grid">
    <c:forEach var="p" items="${produk}">
        <a class="item" href="<c:url value='/produk/${p.id}'/>" style="text-decoration:none;color:inherit">
            <div class="thumb"><img src="<c:url value='/${p.gambar}'/>" alt="<c:out value='${p.nama}'/>"></div>
            <div class="b">
                <h3><c:out value="${p.nama}"/></h3>
                <div class="mut"><c:out value="${p.kategori}"/> &middot; <c:out value="${p.warna}"/></div>
                <div class="price">Rp<fmt:formatNumber value="${p.hargaDasar}" pattern="#,##0"/><span class="mut"> / hari</span></div>

                <%-- Label ukuran; merah bila stok ukuran itu habis --%>
                <div style="margin-top:6px">
                    <c:forEach var="s" items="${p.stok}">
                        <span class="tag ${s.tersedia > 0 ? '' : 'err'}"><c:out value="${s.ukuran}"/></span>
                    </c:forEach>
                </div>
            </div>
        </a>
    </c:forEach>

    <c:if test="${empty produk}"><p class="mut">Tidak ada pakaian yang cocok.</p></c:if>
</div>

<%-- 4. Penjelasan singkat cara menyewa --%>
<section class="cara">
    <h2>Cara menyewa</h2>
    <ol>
        <li><b>Pilih pakaian</b><span>Telusuri katalog dan cek ukuran yang cocok dengan profil Anda.</span></li>
        <li><b>Tentukan tanggal</b><span>Stok dihitung per tanggal, jadi yang tampil tersedia pasti bisa dipesan.</span></li>
        <li><b>Bayar &amp; ambil</b><span>Admin memverifikasi pembayaran, lalu pakaian siap diserahkan.</span></li>
    </ol>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
