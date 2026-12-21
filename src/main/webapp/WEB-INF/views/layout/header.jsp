<%--
    Document   : header
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%--
    HEADER: bagian atas semua halaman (<head>, menu navigasi, pesan).
    Dipanggil tiap halaman dengan: <jsp:include page="header.jsp"><jsp:param name="menu" value="..."/></jsp:include>
    param "menu" dipakai untuk menandai menu yang sedang aktif (class "on").
    Menu yang tampil bergantung pada session "peran": Pelanggan / Admin / belum login.
--%>
<%
    String menu = request.getParameter("menu");
    String peran = (String) session.getAttribute("peran");
    String base = request.getContextPath();   // awalan alamat aplikasi (kosong bila dijalankan lewat mvn)
%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>RentWear - Sewa Pakaian &amp; Fashion</title>
    <%-- Bootstrap 5 dari CDN (butuh internet). Ikon: Material Symbols. --%>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@400,0&display=block">
    <link rel="stylesheet" href="<%= base %>/style.css">
</head>
<body class="d-flex flex-column min-vh-100">
    <nav class="navbar navbar-expand-lg bg-white border-bottom sticky-top">
        <div class="container">
            <a class="navbar-brand d-flex align-items-center gap-2" href="<%= base %>/">
                <span class="brand-logo ms bg-primary text-white rounded-3">checkroom</span>
                <span class="lh-1"><b>RentWear</b><br><small class="text-muted fw-normal" style="font-size:.7rem">Sewa Fashion &amp; Adat</small></span>
            </a>
            <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#menu" aria-label="Menu">
                <span class="navbar-toggler-icon"></span>
            </button>
            <div class="collapse navbar-collapse" id="menu">
                <ul class="navbar-nav ms-auto">
                    <li class="nav-item"><a class="nav-link <%= "katalog".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/">Katalog</a></li>

                    <% if ("Pelanggan".equals(peran)) { %>
                        <%-- Menu Pelanggan --%>
                        <li class="nav-item"><a class="nav-link <%= "riwayat".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/riwayat">Riwayat Sewa</a></li>
                        <li class="nav-item"><a class="nav-link <%= "ukuran".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/ukuran">Ukuran Saya</a></li>
                        <li class="nav-item"><a class="nav-link <%= "profil".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/profil">Profil</a></li>
                        <li class="nav-item"><a class="nav-link" href="<%= base %>/keluar">Keluar</a></li>
                    <% } else if ("Admin".equals(peran)) { %>
                        <%-- Menu Admin --%>
                        <li class="nav-item"><a class="nav-link <%= "admin".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/admin">Pesanan</a></li>
                        <li class="nav-item"><a class="nav-link <%= "produk".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/admin/produk">Kelola Pakaian</a></li>
                        <li class="nav-item"><a class="nav-link <%= "transaksi".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/admin/transaksi">Transaksi</a></li>
                        <li class="nav-item"><a class="nav-link" href="<%= base %>/keluar">Keluar</a></li>
                    <% } else { %>
                        <%-- Belum login --%>
                        <li class="nav-item"><a class="nav-link <%= "login".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/login">Masuk</a></li>
                        <li class="nav-item"><a class="nav-link <%= "daftar".equals(menu) ? "active fw-semibold" : "" %>" href="<%= base %>/daftar">Daftar</a></li>
                    <% } %>
                </ul>
            </div>
        </div>
    </nav>

    <main class="container flex-grow-1 py-4">
        <%-- Pesan dari servlet: "pesan" = berhasil (hijau), "galat" = gagal (kuning) --%>
        <% if (request.getAttribute("pesan") != null) { %>
            <div class="alert alert-success"><%= Tampilan.h(request.getAttribute("pesan")) %></div>
        <% } %>
        <% if (request.getAttribute("galat") != null) { %>
            <div class="alert alert-warning"><%= Tampilan.h(request.getAttribute("galat")) %></div>
        <% } %>
