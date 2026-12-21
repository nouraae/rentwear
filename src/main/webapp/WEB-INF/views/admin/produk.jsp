<%--
    Document   : produk
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%@taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<%--
    HALAMAN ADMIN: KELOLA PAKAIAN (FR-03) di alamat "/admin/produk".
    Data dari AdminProdukController: "produk" = semua pakaian.
    Satu form dipakai untuk TAMBAH dan UBAH:
        - kolom tersembunyi "id" kosong  -> controller menambah produk baru
        - kolom "id" terisi (klik Ubah)  -> controller memperbarui produk itu
    Hapus dikirim ke POST /admin/produk/{id}/hapus.
--%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="produk"/></jsp:include>

<h1>Kelola Pakaian</h1>

<%-- 1. Form tambah / ubah --%>
<div class="card">
    <h3 style="margin-top:0">Tambah / ubah pakaian</h3>
    <form method="post" action="<c:url value='/admin/produk'/>" class="bar" id="form-produk">
        <input type="hidden" name="id">

        <label>Jenis
            <select name="jenis">
                <option value="GAUN">Gaun</option>
                <option value="JAS">Jas</option>
                <option value="ADAT">Pakaian Adat</option>
                <option value="AKSESORIS">Aksesoris</option>
            </select>
        </label>
        <label>Nama<input name="nama" required></label>
        <label>Kategori<input name="kategori" required></label>
        <label>Warna<input name="warna" required></label>
        <label>Harga dasar / hari<input type="number" name="hargaDasar" min="0" step="1000" required></label>
        <label>Atribut khusus (model / jenis jas / asal daerah / jenis aksesoris)<input name="atribut"></label>

        <button class="btn" type="submit">Simpan</button>
        <button class="btn sec" type="reset" id="batal-ubah" style="display:none">Batal ubah</button>
    </form>
</div>

<%-- 2. Tabel semua pakaian --%>
<div class="card">
    <table>
        <tr><th>Nama</th><th>Jenis</th><th>Harga/hari</th><th>Stok per ukuran</th><th>Aksi</th></tr>

        <c:forEach var="p" items="${produk}">
            <tr>
                <td><c:out value="${p.nama}"/></td>
                <td><c:out value="${p.kategori}"/></td>
                <td>Rp<fmt:formatNumber value="${p.hargaDasar}" pattern="#,##0"/></td>
                <td>
                    <c:forEach var="s" items="${p.stok}">
                        <span class="tag"><c:out value="${s.ukuran}"/>: ${s.tersedia}</span>
                    </c:forEach>
                </td>
                <td>
                    <a class="btn sm sec" href="<c:url value='/admin/kalender/${p.id}'/>">Stok &amp; kalender</a>

                    <%-- Tombol Ubah: data produk disimpan di atribut data-*, lalu dibaca script di bawah --%>
                    <button type="button" class="btn sm sec btn-ubah"
                            data-id="${p.id}"
                            data-jenis="<c:out value='${p.jenis}'/>"
                            data-nama="<c:out value='${p.nama}'/>"
                            data-kategori="<c:out value='${p.kategori}'/>"
                            data-warna="<c:out value='${p.warna}'/>"
                            data-harga="${p.hargaDasar}"
                            data-atribut="<c:out value='${p.atribut}'/>">Ubah</button>

                    <form method="post" action="<c:url value='/admin/produk/${p.id}/hapus'/>" style="display:inline"
                            onsubmit="return confirm('Hapus pakaian ini?')">
                        <button class="btn sm red" type="submit">Hapus</button>
                    </form>
                </td>
            </tr>
        </c:forEach>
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
