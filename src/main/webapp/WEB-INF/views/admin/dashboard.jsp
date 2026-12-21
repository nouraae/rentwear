<%--
    Document   : dashboard
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan"%>
<%--
    HALAMAN ADMIN: PESANAN MASUK (FR-14) di alamat "/admin".
    Data dari AdminSewaServlet: "daftar" = semua pesanan.
    Aksi: "Serahkan" (status DIPESAN -> SEDANG_DISEWA) dan "Catat kembali" (SEDANG_DISEWA -> DIKEMBALIKAN).
--%>
<%
    String base = request.getContextPath();
    List<Map<String, Object>> daftar = Tampilan.daftar(request.getAttribute("daftar"));
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="admin"/></jsp:include>

<h1 class="h3 mb-3">Pesanan Masuk</h1>

<div class="card card-body mb-3">
    <table class="table table-hover align-middle mb-0">
        <tr><th>#</th><th>Pesanan</th><th>Periode</th><th>Status</th><th>Aksi</th></tr>

        <% for (Map<String, Object> s : daftar) {
               String status = (String) s.get("status"); %>
            <tr>
                <td><%= s.get("id") %></td>
                <td>
                    <% for (Map<String, Object> i : Tampilan.daftar(s.get("items"))) { %>
                        <%= Tampilan.h(i.get("nama")) %> (<%= Tampilan.h(i.get("ukuran")) %>) x<%= i.get("jumlah") %><br>
                    <% } %>
                </td>
                <td><%= s.get("mulai") %> s.d. <%= s.get("selesai") %></td>
                <td><span class="badge rounded-pill text-bg-warning"><%= Tampilan.h(s.get("statusLabel")) %></span></td>
                <td>
                    <%-- Pesanan sudah dibayar dan lunas: admin menyerahkan pakaian --%>
                    <% if ("DIPESAN".equals(status)) { %>
                        <form method="post" action="<%= base %>/admin/sewa/serahkan?id=<%= s.get("id") %>" style="display:inline">
                            <button class="btn btn-sm btn-primary" type="submit">Serahkan</button>
                        </form>
                    <% } %>

                    <%-- Pakaian sedang disewa: admin mencatat pengembalian beserta kondisinya --%>
                    <% if ("SEDANG_DISEWA".equals(status)) { %>
                        <form method="post" action="<%= base %>/admin/sewa/kembali?id=<%= s.get("id") %>" class="bar d-flex flex-wrap gap-2 align-items-end mb-3" style="margin:0">
                            <input class="form-control" type="date" name="tglKembali" required style="height:34px">
                            <select class="form-select" name="kondisi" style="height:34px">
                                <option value="BAIK">Baik</option>
                                <option value="RUSAK_RINGAN">Rusak ringan</option>
                                <option value="RUSAK_BERAT">Rusak berat</option>
                            </select>
                            <button class="btn btn-sm btn-primary" type="submit">Catat kembali</button>
                        </form>
                    <% } %>
                </td>
            </tr>
        <% } %>
    </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
