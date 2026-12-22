<%--
    Document   : produk-detail
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN DETAIL PAKAIAN (FR-04, FR-06, FR-10) di alamat "/produk?id=1".
    Data dari KatalogController: "p" = produk (nama, kategori, warna, hargaDasar, gambar, stok, spesifikasi).
    Form pesan dikirim ke POST /sewa (SewaController).
--%>
<%
    String base = request.getContextPath();
    boolean pelanggan = "Pelanggan".equals(session.getAttribute("peran"));
    Map<String, Object> p = Tampilan.peta(request.getAttribute("p"));
    Map<String, Object> spesifikasi = Tampilan.peta(p.get("spesifikasi"));
    Object rekomendasi = request.getAttribute("rekomendasi");
    Object peringatan = request.getAttribute("peringatan");
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="katalog"/></jsp:include>

<div class="row g-4">
    <%-- Kolom kiri: gambar --%>
    <div class="col-md-5">
        <div class="card mb-3 overflow-hidden">
            <div class="thumb"><img src="<%= base %>/<%= Tampilan.h(p.get("gambar")) %>" alt="<%= Tampilan.h(p.get("nama")) %>"></div>
        </div>
    </div>

    <%-- Kolom kanan: info + form pesan --%>
    <div class="col-md-7">
        <div class="card card-body mb-3">
            <h1 class="h3"><%= Tampilan.h(p.get("nama")) %></h1>
            <div class="text-muted small"><%= Tampilan.h(p.get("kategori")) %> &middot; <%= Tampilan.h(p.get("warna")) %></div>
            <div class="fs-4 fw-semibold text-primary">
                Rp<%= Tampilan.rupiah(p.get("hargaDasar")) %> <span class="text-muted small">/ hari</span>
            </div>

            <%-- Spesifikasi khusus tiap jenis (model, bahan, asal daerah, dst) --%>
            <dl class="row my-3">
                <% for (Map.Entry<String, Object> e : spesifikasi.entrySet()) { %>
                    <dt class="col-sm-4 fw-normal text-muted"><%= Tampilan.h(e.getKey()) %></dt><dd class="col-sm-8"><%= Tampilan.h(e.getValue()) %></dd>
                <% } %>
            </dl>

            <form method="post" action="<%= base %>/sewa">
                <input type="hidden" name="produkId" value="<%= p.get("id") %>">
                <input type="hidden" name="lanjut" value="<%= peringatan != null %>">

                <%-- Pilih ukuran. Ukuran yang stoknya habis dinonaktifkan. --%>
                <b>Ukuran</b>

                <%-- FR-09: rekomendasi dari PanduanUkuran.tentukanUkuran(), contoh "Ukuran Anda untuk gaun ini: M".
                     Controller mengisi "rekomendasi" hanya bila pelanggan login, sudah mengisi ukuran, dan produk bukan aksesoris. --%>
                <% if (rekomendasi != null) { %>
                    <div class="alert alert-success">Ukuran Anda untuk <%= Tampilan.h(p.get("kategori")) %> ini: <b><%= Tampilan.h(rekomendasi) %></b></div>
                <% } else { %>
                    <span class="text-muted small">(isi <a href="<%= base %>/ukuran">ukuran badan</a> untuk melihat rekomendasi)</span>
                <% } %>

                <%-- FR-09: peringatan bila ukuran yang dipilih tidak cocok. Pelanggan tetap boleh memesan (pilihan akhir ada di pelanggan).
                     Alur: pelanggan menekan "Pesan sekarang" -> SewaController membandingkan ukuran (PanduanUkuran.bandingkanUkuran())
                     -> bila tidak cocok, kembali ke halaman ini dengan "peringatan" dan tombol berubah jadi "Tetap pesan"
                     (mengirim lanjut=true), sehingga pilihan akhir tetap di pelanggan. --%>
                <% if (peringatan != null) { %>
                    <div class="alert alert-warning"><%= Tampilan.h(peringatan) %></div>
                <% } %>
                <div class="sizes">
                    <% for (Map<String, Object> s : Tampilan.daftar(p.get("stok"))) {
                           int sisa = Tampilan.angka(s.get("tersedia")); %>
                        <label class="sz <%= sisa > 0 ? "" : "off" %>" style="flex-direction:column">
                            <input type="radio" name="ukuran" value="<%= Tampilan.h(s.get("ukuran")) %>"
                                    <%= sisa > 0 ? "" : "disabled" %> required style="display:none">
                            <%= Tampilan.h(s.get("ukuran")) %><br><small>sisa <%= sisa %></small>
                        </label>
                    <% } %>
                </div>

                <%-- Tanggal dan jumlah --%>
                <div class="bar d-flex flex-wrap gap-2 align-items-end mb-3">
                    <label>Mulai<input class="form-control" type="date" name="mulai" required></label>
                    <label>Selesai<input class="form-control" type="date" name="selesai" required></label>
                    <label>Jumlah<input class="form-control" type="number" name="jumlah" min="1" value="1" style="width:90px"></label>
                </div>

                <%-- Hanya Pelanggan yang boleh memesan --%>
                <% if (pelanggan) { %>
                    <button class="btn btn-primary" type="submit"><%= peringatan != null ? "Tetap pesan" : "Pesan sekarang" %></button>
                <% } else { %>
                    <a class="btn btn-primary" href="<%= base %>/login">Masuk untuk memesan</a>
                <% } %>
            </form>
        </div>

        <%-- Ketentuan sewa. Rumus denda: hari telat x tarif harian (lihat model/DataPengembalian.java) --%>
        <div class="card card-body bg-light mt-3">
            <h3 class="h6">Ketentuan sewa</h3>
            <ul class="text-muted small mb-0">
                <li>Total dihitung otomatis sesuai jenis pakaian saat pesanan dibuat.</li>
                <li>Pesanan dapat dibatalkan sebelum status "Sedang disewa".</li>
                <li>Keterlambatan dikenai denda sebesar tarif harian &times; jumlah hari telat.</li>
            </ul>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
