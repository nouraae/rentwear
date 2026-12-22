<%--
    Document   : katalog
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN KATALOG (FR-05) di alamat "/".
    Data dari KatalogController: "produk" = daftar pakaian (sudah difilter).
    Filter dikirim lewat GET, nilainya dibaca lagi lewat request.getParameter agar pilihan tetap terlihat.
--%>
<%
    String base = request.getContextPath();
    boolean pelanggan = "Pelanggan".equals(session.getAttribute("peran"));
    List<Map<String, Object>> produk = Tampilan.daftar(request.getAttribute("produk"));

    // nilai filter yang sedang dipilih ("" bila kosong)
    String q = request.getParameter("q") == null ? "" : request.getParameter("q");
    String kategori = request.getParameter("kategori") == null ? "" : request.getParameter("kategori");
    String ukuran = request.getParameter("ukuran") == null ? "" : request.getParameter("ukuran");
    String hargaMaks = request.getParameter("hargaMaks") == null ? "" : request.getParameter("hargaMaks");
    String urut = request.getParameter("urut") == null ? "" : request.getParameter("urut");
    String sesuai = request.getParameter("sesuai") == null ? "" : request.getParameter("sesuai");
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="katalog"/></jsp:include>

<%-- 1. Banner atas --%>
<section class="row align-items-center g-4 bg-primary text-white rounded-4 p-4 mb-4 mx-0">
    <div class="col-lg-7">
        <span class="badge rounded-pill text-bg-warning"><span class="ms">auto_awesome</span> Cek jadwal &amp; cocokkan ukuran otomatis</span>
        <h1 class="display-6 fw-bold my-3">Tampil Memukau Tanpa Harus Beli Baru</h1>
        <p>Pilih gaun pesta, jas formal, atau pakaian adat. Pastikan stok tersedia di tanggal acaramu dan pas dengan ukuran tubuhmu sebelum memesan.</p>
        <div class="d-flex flex-wrap gap-2">
            <a class="btn btn-warning" href="#hasil">Jelajahi katalog <span class="ms">arrow_downward</span></a>
            <% if (pelanggan) { %>
                <a class="btn btn-light" href="<%= base %>/ukuran"><span class="ms">straighten</span>Hitung ukuran tubuh</a>
            <% } %>
        </div>
    </div>
    <div class="col-lg-5"><img class="hero-img rounded-4" src="<%= base %>/img/butik.png" alt="Koleksi gaun, jas, dan kebaya RentWear"></div>
</section>

<%-- 2. Form cari, filter, dan urut --%>
<form class="card card-body mb-3 bar d-flex flex-row flex-wrap gap-2 align-items-end" method="get" action="<%= base %>/">
    <label>Cari
        <input class="form-control" name="q" value="<%= Tampilan.h(q) %>" placeholder="nama / kategori / warna">
    </label>

    <label>Jenis
        <select class="form-select" name="kategori">
            <option value="">Semua</option>
            <option value="GAUN"      <%= kategori.equals("GAUN") ? "selected" : "" %>>Gaun</option>
            <option value="JAS"       <%= kategori.equals("JAS") ? "selected" : "" %>>Jas</option>
            <option value="ADAT"      <%= kategori.equals("ADAT") ? "selected" : "" %>>Pakaian Adat</option>
            <option value="AKSESORIS" <%= kategori.equals("AKSESORIS") ? "selected" : "" %>>Aksesoris</option>
        </select>
    </label>

    <label>Ukuran
        <select class="form-select" name="ukuran">
            <option value="">Semua</option>
            <% for (String u : new String[]{"S", "M", "L", "XL"}) { %>
                <option <%= ukuran.equals(u) ? "selected" : "" %>><%= u %></option>
            <% } %>
        </select>
    </label>

    <label>Harga maks/hari
        <input class="form-control" name="hargaMaks" type="number" min="0" step="10000" value="<%= Tampilan.h(hargaMaks) %>" style="width:130px">
    </label>

    <label>Urutkan
        <select class="form-select" name="urut">
            <option value="">-</option>
            <option value="naik"  <%= urut.equals("naik") ? "selected" : "" %>>Harga termurah</option>
            <option value="turun" <%= urut.equals("turun") ? "selected" : "" %>>Harga termahal</option>
        </select>
    </label>

    <%-- Filter "sesuai ukuran saya" hanya untuk Pelanggan yang login (FR-09) --%>
    <% if (pelanggan) { %>
        <label class="form-check-label d-flex flex-row align-items-center gap-2 mb-2">
            <input class="form-check-input mt-0" type="checkbox" name="sesuai" value="true" <%= sesuai.equals("true") ? "checked" : "" %>> Sesuai ukuran saya
        </label>
    <% } %>

    <button class="btn btn-primary" type="submit">Terapkan</button>
</form>

<%-- 3. Daftar pakaian: satu kartu per produk --%>
<div id="hasil" class="row row-cols-2 row-cols-md-3 row-cols-lg-4 g-3">
    <% for (Map<String, Object> p : produk) { %>
        <div class="col">
        <a class="item card h-100 text-decoration-none text-reset" href="<%= base %>/produk?id=<%= p.get("id") %>">
            <div class="thumb"><img src="<%= base %>/<%= Tampilan.h(p.get("gambar")) %>" alt="<%= Tampilan.h(p.get("nama")) %>"></div>
            <div class="card-body">
                <h3 class="h6 mb-1"><%= Tampilan.h(p.get("nama")) %></h3>
                <div class="text-muted small"><%= Tampilan.h(p.get("kategori")) %> &middot; <%= Tampilan.h(p.get("warna")) %></div>
                <div class="fw-semibold text-primary">Rp<%= Tampilan.rupiah(p.get("hargaDasar")) %><span class="text-muted small"> / hari</span></div>

                <%-- Label ukuran; merah bila stok ukuran itu habis --%>
                <div style="margin-top:6px">
                    <% for (Map<String, Object> s : Tampilan.daftar(p.get("stok"))) { %>
                        <span class="badge rounded-pill <%= Tampilan.angka(s.get("tersedia")) > 0 ? "text-bg-light border" : "text-bg-danger" %>"><%= Tampilan.h(s.get("ukuran")) %></span>
                    <% } %>
                </div>
            </div>
        </a>
        </div>
    <% } %>

    <% if (produk.isEmpty()) { %><p class="text-muted small">Tidak ada pakaian yang cocok.</p><% } %>
</div>

<%-- 4. Penjelasan singkat cara menyewa --%>
<section class="card card-body bg-light mt-5 p-4">
    <h2 class="h4 mb-3">Cara menyewa</h2>
    <ol class="row row-cols-1 row-cols-md-3 g-3 list-unstyled mb-0">
        <li class="col"><b class="d-block">1. Pilih pakaian</b><span class="text-muted">Telusuri katalog dan cek ukuran yang cocok dengan profil Anda.</span></li>
        <li class="col"><b class="d-block">2. Tentukan tanggal</b><span class="text-muted">Stok dihitung per tanggal, jadi yang tampil tersedia pasti bisa dipesan.</span></li>
        <li class="col"><b class="d-block">3. Bayar &amp; ambil</b><span class="text-muted">Admin memverifikasi pembayaran, lalu pakaian siap diserahkan.</span></li>
    </ol>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
