<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="produk"/></jsp:include>
<h1>Kelola Pakaian</h1>
<div class="card"><h3 style="margin-top:0">Tambah / ubah pakaian</h3>
  <form method="post" action="<c:url value='/admin/produk'/>" class="bar">
    <input type="hidden" name="id">
    <label>Jenis<select name="jenis"><option value="GAUN">Gaun</option><option value="JAS">Jas</option><option value="ADAT">Pakaian Adat</option><option value="AKSESORIS">Aksesoris</option></select></label>
    <label>Nama<input name="nama" required></label>
    <label>Kategori<input name="kategori" required></label>
    <label>Warna<input name="warna" required></label>
    <label>Harga dasar / hari<input type="number" name="hargaDasar" min="0" step="1000" required></label>
    <label>Atribut khusus (model / jenis jas / asal daerah / jenis aksesoris)<input name="atribut"></label>
    <button class="btn" type="submit">Simpan</button>
  </form></div>
<div class="card"><table><tr><th>Nama</th><th>Jenis</th><th>Harga/hari</th><th>Stok per ukuran</th><th>Aksi</th></tr>
  <c:forEach var="p" items="${produk}"><tr>
    <td><c:out value="${p.nama}"/></td><td><c:out value="${p.kategori}"/></td>
    <td>Rp<fmt:formatNumber value="${p.hargaDasar}" pattern="#,##0"/></td>
    <td><c:forEach var="s" items="${p.stok}"><span class="tag"><c:out value="${s.ukuran}"/>: ${s.tersedia}</span></c:forEach></td>
    <td><a class="btn sm sec" href="<c:url value='/admin/kalender/${p.id}'/>">Stok &amp; kalender</a>
      <form method="post" action="<c:url value='/admin/produk/${p.id}/hapus'/>" style="display:inline" onsubmit="return confirm('Hapus pakaian ini?')"><button class="btn sm red" type="submit">Hapus</button></form></td>
  </tr></c:forEach></table></div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
