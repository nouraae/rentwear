<%--
    Document   : transaksi
    Author     : Tiara
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN ADMIN: VERIFIKASI TRANSAKSI (FR-13) di alamat "/admin/transaksi".
    Data dari AdminController: "daftar" = semua transaksi.
    Tombol Setujui/Tolak dikirim ke POST /admin/transaksi/verifikasi?id=.. dengan setuju=true/false.
--%>
<%
    String base = request.getContextPath();
    List<Map<String, Object>> daftar = Tampilan.daftar(request.getAttribute("daftar"));
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="transaksi"/></jsp:include>

<h1 class="h3 mb-3">Verifikasi Transaksi</h1>

<div class="card card-body mb-3">
    <table class="table table-hover align-middle mb-0">
        <tr><th>#</th><th>Pesanan</th><th>Pelanggan</th><th>Metode</th><th>Total</th><th>Status</th><th>Aksi</th></tr>

        <% for (Map<String, Object> t : daftar) {
               String warna = "LUNAS".equals(t.get("status")) ? "success" : "DITOLAK".equals(t.get("status")) ? "danger" : "warning"; %>
            <tr>
                <td><%= t.get("id") %></td>
                <td>#<%= t.get("idSewa") %></td>
                <td><%= Tampilan.h(t.get("pelanggan")) %></td>
                <td>
                    <%= Tampilan.h(t.get("metode")) %>
                    <div class="text-muted small"><%= Tampilan.h(t.get("rincian")) %></div>
                    <% if (Boolean.TRUE.equals(t.get("adaBukti"))) { %>
                        <a class="small" target="_blank" href="<%= base %>/admin/transaksi/bukti?id=<%= t.get("id") %>">Lihat bukti</a>
                    <% } %>
                </td>
                <td>Rp<%= Tampilan.rupiah(t.get("total")) %></td>
                <td><span class="badge rounded-pill text-bg-<%= warna %>"><%= Tampilan.h(t.get("statusLabel")) %></span></td>
                <td>
                    <a class="btn btn-sm btn-outline-secondary" href="<%= base %>/transaksi/struk?id=<%= t.get("id") %>">Struk</a>
                    <%-- Tombol hanya muncul bila transaksi menunggu verifikasi --%>
                    <% if ("MENUNGGU_VERIFIKASI".equals(t.get("status"))) { %>
                        <form method="post" action="<%= base %>/admin/transaksi/verifikasi?id=<%= t.get("id") %>" style="display:inline">
                            <input type="hidden" name="setuju" value="true">
                            <button class="btn btn-sm btn-primary" type="submit">Setujui</button>
                        </form>
                        <form method="post" action="<%= base %>/admin/transaksi/verifikasi?id=<%= t.get("id") %>" style="display:inline">
                            <input type="hidden" name="setuju" value="false">
                            <button class="btn btn-sm btn-danger" type="submit">Tolak</button>
                        </form>
                    <% } %>
                </td>
            </tr>
        <% } %>
    </table>

    <% if (daftar.isEmpty()) { %><p class="text-muted small">Belum ada transaksi.</p><% } %>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
