<%--
    Document   : produk
    Author     : MillaShinta
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN ADMIN: KELOLA PAKAIAN (FR-03) di alamat "/admin/produk".
    Data dari AdminController: "produk" = semua pakaian.
    Satu form dipakai untuk TAMBAH dan UBAH:
        - kolom tersembunyi "id" kosong  -> servlet menambah produk baru
        - kolom "id" terisi (klik Ubah)  -> servlet memperbarui produk itu
    Stok per ukuran diisi di form yang sama (stokS, stokM, stokL, stokXL, stokAll).
    Hapus dikirim ke POST /admin/produk/hapus?id=...
--%>
<%
    String base = request.getContextPath();
    List<Map<String, Object>> produk = Tampilan.daftar(request.getAttribute("produk"));
%>
<%!
    // stok per ukuran sebagai teks "S=2;M=3" untuk dibaca script tombol Ubah
    String stokTeks(java.util.Map<String, Object> p) {
        StringBuilder sb = new StringBuilder();
        for (java.util.Map<String, Object> s : Tampilan.daftar(p.get("stok"))) {
            sb.append(s.get("ukuran")).append('=').append(s.get("tersedia")).append(';');
        }
        return sb.toString();
    }
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="produk"/></jsp:include>

<h1 class="h3 mb-3">Kelola Pakaian</h1>
<% if (request.getAttribute("pesan") != null) { %><div class="alert alert-success"><%= Tampilan.h(request.getAttribute("pesan")) %></div><% } %>
<% if (request.getAttribute("galat") != null) { %><div class="alert alert-danger"><%= Tampilan.h(request.getAttribute("galat")) %></div><% } %>
<% if (request.getAttribute("peringatan") != null) { %><div class="alert alert-warning"><%= Tampilan.h(request.getAttribute("peringatan")) %></div><% } %>

<%-- 1. Form tambah / ubah --%>
<div class="card card-body mb-3">
    <h3 class="h5">Tambah / ubah pakaian</h3>
    <form method="post" action="<%= base %>/admin/produk" class="bar d-flex flex-wrap gap-2 align-items-end mb-3" id="form-produk">
        <input type="hidden" name="id">

        <label>Jenis
            <select class="form-select" name="jenis">
                <option value="GAUN">Gaun</option>
                <option value="JAS">Jas</option>
                <option value="ADAT">Pakaian Adat</option>
                <option value="AKSESORIS">Aksesoris</option>
            </select>
        </label>
        <label>Nama<input class="form-control" name="nama" required></label>
        <label>Kategori<input class="form-control" name="kategori" required></label>
        <label>Warna<input class="form-control" name="warna" required></label>
        <label>Harga dasar / hari<input class="form-control" type="number" name="hargaDasar" min="0" step="1000" required></label>
        <label>Bahan<input class="form-control" name="bahan" placeholder="Brokat / Wol (kosongkan untuk aksesoris)"></label>
        <label>Atribut khusus (model / jenis jas / asal daerah / jenis aksesoris)<input class="form-control" name="atribut"></label>
        <label>Biaya pembersihan (khusus jas)<input class="form-control" type="number" name="biayaPembersihan" min="0" step="1000"></label>

        <%-- Stok awal per ukuran (isi 0 bila ukuran tidak ada). Aksesoris memakai kolom "All Size". --%>
        <b style="width:100%">Stok per ukuran</b>
        <label>S<input class="form-control" type="number" name="stokS" min="0" value="0" style="width:80px"></label>
        <label>M<input class="form-control" type="number" name="stokM" min="0" value="0" style="width:80px"></label>
        <label>L<input class="form-control" type="number" name="stokL" min="0" value="0" style="width:80px"></label>
        <label>XL<input class="form-control" type="number" name="stokXL" min="0" value="0" style="width:80px"></label>
        <label>All Size<input class="form-control" type="number" name="stokAll" min="0" value="0" style="width:80px"></label>

        <button class="btn btn-primary" type="submit">Simpan</button>
        <button class="btn btn-outline-secondary" type="reset" id="batal-ubah" style="display:none">Batal ubah</button>
    </form>
</div>

<%-- 2. Tabel semua pakaian --%>
<div class="card card-body mb-3">
    <table class="table table-hover align-middle mb-0">
        <tr><th>Nama</th><th>Jenis</th><th>Harga/hari</th><th>Stok per ukuran</th><th>Aksi</th></tr>

        <% for (Map<String, Object> p : produk) { %>
            <tr>
                <td><%= Tampilan.h(p.get("nama")) %></td>
                <td><%= Tampilan.h(p.get("kategori")) %></td>
                <td>Rp<%= Tampilan.rupiah(p.get("hargaDasar")) %></td>
                <td>
                    <% for (Map<String, Object> s : Tampilan.daftar(p.get("stok"))) { %>
                        <span class="badge rounded-pill text-bg-light border"><%= Tampilan.h(s.get("ukuran")) %>: <%= s.get("tersedia") %></span>
                    <% } %>
                </td>
                <td>
                    <a class="btn btn-sm btn-outline-secondary" href="<%= base %>/admin/kalender?id=<%= p.get("id") %>">Stok &amp; kalender</a>

                    <%-- Tombol Ubah: data produk disimpan di atribut data-*, lalu dibaca script di bawah --%>
                    <button type="button" class="btn btn-sm btn-outline-secondary btn-ubah"
                            data-id="<%= p.get("id") %>"
                            data-jenis="<%= Tampilan.h(p.get("jenis")) %>"
                            data-nama="<%= Tampilan.h(p.get("nama")) %>"
                            data-kategori="<%= Tampilan.h(p.get("kategori")) %>"
                            data-warna="<%= Tampilan.h(p.get("warna")) %>"
                            data-harga="<%= p.get("hargaDasar") %>"
                            data-bahan="<%= Tampilan.h(p.get("bahan")) %>"
                            data-biaya="<%= p.get("biayaPembersihan") == null ? "" : p.get("biayaPembersihan") %>"
                            data-stok="<%= Tampilan.h(stokTeks(p)) %>"
                            data-atribut="<%= Tampilan.h(p.get("atribut")) %>">Ubah</button>

                    <form method="post" action="<%= base %>/admin/produk/hapus?id=<%= p.get("id") %>" style="display:inline"
                            onsubmit="return confirm('Hapus pakaian ini?')">
                        <button class="btn btn-sm btn-danger" type="submit">Hapus</button>
                    </form>
                </td>
            </tr>
        <% } %>
    </table>
</div>

<%-- Script tombol Ubah: klik -> isi form di atas dengan data baris itu --%>
<script>
    (function () {
        var form  = document.getElementById('form-produk');
        var batal = document.getElementById('batal-ubah');

        document.querySelectorAll('.btn-ubah').forEach(function (tombol) {
            tombol.addEventListener('click', function () {
                var d = tombol.dataset;
                form.elements['id'].value = d.id;          // id terisi = mode ubah
                form.jenis.value          = d.jenis;
                form.nama.value           = d.nama;
                form.kategori.value       = d.kategori;
                form.warna.value          = d.warna;
                form.hargaDasar.value     = d.harga;
                form.atribut.value        = d.atribut || '';
                form.bahan.value          = d.bahan || '';
                form.biayaPembersihan.value = d.biaya || '';
                // isi stok tiap ukuran dari teks "S=2;M=3"
                ['S', 'M', 'L', 'XL', 'All'].forEach(function (u) { form['stok' + u].value = 0; });
                (d.stok || '').split(';').forEach(function (x) {
                    var kv = x.split('=');
                    if (kv.length === 2) form['stok' + kv[0].replace(' Size', '')].value = kv[1];
                });
                batal.style.display = '';                  // tampilkan tombol "Batal ubah"
                form.scrollIntoView({behavior: 'smooth'});
                form.nama.focus();
            });
        });

        // Batal ubah: kosongkan id agar form kembali ke mode tambah
        batal.addEventListener('click', function () {
            form.elements['id'].value = '';
            batal.style.display = 'none';
        });
    })();
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
