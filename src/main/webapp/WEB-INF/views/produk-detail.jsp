<%--
    Document   : produk-detail
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%--
    HALAMAN DETAIL PAKAIAN (FR-04, FR-06, FR-10) di alamat "/produk/{id}".
    Data dari KatalogController: "p" = produk (nama, kategori, warna, hargaDasar, gambar, stok, spesifikasi).
    Form pesan dikirim ke POST /sewa (SewaController).
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="katalog"/></jsp:include>

<div class="row">
    <%-- Kolom kiri: gambar --%>
    <div class="col">
        <div class="card">
            <div class="thumb"><img src="<c:url value='/${p.gambar}'/>" alt="<c:out value='${p.nama}'/>"></div>
        </div>
    </div>

    <%-- Kolom kanan: info + form pesan --%>
    <div class="col">
        <div class="card">
            <h1 style="margin-top:0"><c:out value="${p.nama}"/></h1>
            <div class="mut"><c:out value="${p.kategori}"/> &middot; <c:out value="${p.warna}"/></div>
            <div class="price" style="font-size:1.3rem">
                Rp<fmt:formatNumber value="${p.hargaDasar}" pattern="#,##0"/> <span class="mut">/ hari</span>
            </div>

            <%-- Spesifikasi khusus tiap jenis (model, bahan, asal daerah, dst) --%>
            <dl class="spek">
                <c:forEach var="e" items="${p.spesifikasi}">
                    <dt><c:out value="${e.key}"/></dt><dd><c:out value="${e.value}"/></dd>
                </c:forEach>
            </dl>

            <form method="post" action="<c:url value='/sewa'/>">
                <input type="hidden" name="produkId" value="${p.id}">
                <input type="hidden" name="lanjut" value="${not empty peringatan}">

                <%-- Pilih ukuran. Ukuran yang stoknya habis dinonaktifkan. --%>
                <b>Ukuran</b>

                <%-- FR-09: rekomendasi dari PanduanUkuran.tentukanUkuran(), contoh "Ukuran Anda untuk gaun ini: M".
                     Controller mengisi "rekomendasi" hanya bila pelanggan login, sudah mengisi ukuran, dan produk bukan aksesoris. --%>
                <c:if test="${not empty rekomendasi}">
                    <div class="alert ok">Ukuran Anda untuk <c:out value="${p.kategori}"/> ini: <b><c:out value="${rekomendasi}"/></b></div>
                </c:if>
                <c:if test="${empty rekomendasi}">
                    <span class="mut">(isi <a href="<c:url value='/ukuran'/>">ukuran badan</a> untuk melihat rekomendasi)</span>
                </c:if>

                <%-- FR-09: peringatan bila ukuran yang dipilih tidak cocok. Pelanggan tetap boleh memesan (pilihan akhir ada di pelanggan).
                     Alur: pelanggan menekan "Pesan sekarang" -> SewaController membandingkan ukuran (PanduanUkuran.bandingkanUkuran())
                     -> bila tidak cocok, kembali ke halaman ini dengan "peringatan" dan tombol berubah jadi "Tetap pesan"
                     (mengirim lanjut=true), sehingga pilihan akhir tetap di pelanggan. --%>
                <c:if test="${not empty peringatan}">
                    <div class="alert warn"><c:out value="${peringatan}"/></div>
                </c:if>
                <div class="sizes">
                    <c:forEach var="s" items="${p.stok}">
                        <label class="sz ${s.tersedia > 0 ? '' : 'off'}" style="flex-direction:column">
                            <input type="radio" name="ukuran" value="<c:out value='${s.ukuran}'/>"
                                    ${s.tersedia > 0 ? '' : 'disabled'} required style="display:none">
                            <c:out value="${s.ukuran}"/><br><small>sisa ${s.tersedia}</small>
                        </label>
                    </c:forEach>
                </div>

                <%-- Tanggal dan jumlah --%>
                <div class="bar">
                    <label>Mulai<input type="date" name="mulai" required></label>
                    <label>Selesai<input type="date" name="selesai" required></label>
                    <label>Jumlah<input type="number" name="jumlah" min="1" value="1" style="width:90px"></label>
                </div>

                <%-- Hanya Pelanggan yang boleh memesan --%>
                <c:choose>
                    <c:when test="${sessionScope.peran == 'Pelanggan'}">
                        <button class="btn" type="submit">${not empty peringatan ? 'Tetap pesan' : 'Pesan sekarang'}</button>
                    </c:when>
                    <c:otherwise>
                        <a class="btn" href="<c:url value='/login'/>">Masuk untuk memesan</a>
                    </c:otherwise>
                </c:choose>
            </form>
        </div>

        <%-- Ketentuan sewa. Rumus denda: hari telat x tarif harian (lihat model/DataPengembalian.java) --%>
        <div class="card ketentuan">
            <h3 style="margin-top:0">Ketentuan sewa</h3>
            <ul>
                <li>Total dihitung otomatis sesuai jenis pakaian saat pesanan dibuat.</li>
                <li>Pesanan dapat dibatalkan sebelum status "Sedang disewa".</li>
                <li>Keterlambatan dikenai denda sebesar tarif harian &times; jumlah hari telat.</li>
            </ul>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
