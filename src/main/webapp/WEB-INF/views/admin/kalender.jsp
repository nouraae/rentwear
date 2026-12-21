<%--
    Document   : kalender
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN ADMIN: STOK & KALENDER (FR-07) di alamat "/admin/kalender?id=1".
    Data dari AdminStokServlet: "p" = produk, "jadwal" = reservasi produk ini.
    Form stok dikirim ke POST /admin/kalender/stok?id=.. dengan aksi: tambah | kurangi | rusak.
--%>
<%
    String base = request.getContextPath();
    Map<String, Object> p = Tampilan.peta(request.getAttribute("p"));
    List<Map<String, Object>> jadwal = Tampilan.daftar(request.getAttribute("jadwal"));
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="produk"/></jsp:include>

<h1 class="h3 mb-3">Stok &amp; Kalender: <%= Tampilan.h(p.get("nama")) %></h1>

<%-- 1. Stok per ukuran, tiap baris punya form ubah stok --%>
<div class="card card-body mb-3">
    <h3 class="h5">Stok per ukuran</h3>
    <table class="table table-hover align-middle mb-0">
        <tr><th>Ukuran</th><th>Tersedia</th><th>Ubah</th></tr>

        <% for (Map<String, Object> s : Tampilan.daftar(p.get("stok"))) { %>
            <tr>
                <td><%= Tampilan.h(s.get("ukuran")) %></td>
                <td><%= s.get("tersedia") %></td>
                <td>
                    <form method="post" action="<%= base %>/admin/kalender/stok?id=<%= p.get("id") %>" class="bar d-flex flex-wrap gap-2 align-items-end mb-3" style="margin:0">
                        <input type="hidden" name="ukuran" value="<%= Tampilan.h(s.get("ukuran")) %>">
                        <input class="form-control" type="number" name="jumlah" min="1" value="1" style="width:80px;height:34px">
                        <select class="form-select" name="aksi" style="height:34px">
                            <option value="tambah">Tambah stok</option>
                            <option value="kurangi">Kurangi stok</option>
                            <option value="rusak">Tandai rusak</option>
                        </select>
                        <button class="btn btn-sm btn-primary" type="submit">Terapkan</button>
                    </form>
                </td>
            </tr>
        <% } %>
    </table>
</div>

<%-- 2. Kalender pemakaian: kapan produk ini sudah dipesan --%>
<div class="card card-body mb-3">
    <h3 class="h5">Kalender pemakaian</h3>
    <table class="table table-hover align-middle mb-0">
        <tr><th>Ukuran</th><th>Jumlah</th><th>Mulai</th><th>Selesai</th></tr>
        <% for (Map<String, Object> j : jadwal) { %>
            <tr><td><%= Tampilan.h(j.get("ukuran")) %></td><td><%= j.get("jumlah") %></td><td><%= j.get("mulai") %></td><td><%= j.get("selesai") %></td></tr>
        <% } %>
    </table>
    <% if (jadwal.isEmpty()) { %><p class="text-muted small">Belum ada reservasi.</p><% } %>
</div>

<a class="btn btn-outline-secondary" href="<%= base %>/admin/produk">Kembali</a>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
