<%--
    Document   : header
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="jakarta.tags.core"%>
<%--
    HEADER: bagian atas semua halaman (<head>, menu navigasi, pesan).
    Dipanggil tiap halaman dengan: <jsp:include page="header.jsp"><jsp:param name="menu" value="..."/></jsp:include>
    param "menu" dipakai untuk menandai menu yang sedang aktif (class "on").
    Menu yang tampil bergantung pada sessionScope.peran: Pelanggan / Admin / belum login.
--%>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>RentWear - Sewa Pakaian &amp; Fashion</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Fredoka:wght@500;600&family=Varela+Round&display=swap">
    <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@400,0&display=block">
    <link rel="stylesheet" href="<c:url value='/style.css'/>">
</head>
<body>
    <header class="nav">
        <a class="brand" href="<c:url value='/'/>">
            <span class="logo ms">checkroom</span>
            <span class="bt"><b>RentWear</b><small>Sewa Fashion &amp; Adat</small></span>
        </a>

        <nav>
            <a href="<c:url value='/'/>" class="${param.menu == 'katalog' ? 'on' : ''}">Katalog</a>

            <c:choose>
                <%-- Menu Pelanggan --%>
                <c:when test="${sessionScope.peran == 'Pelanggan'}">
                    <a href="<c:url value='/riwayat'/>" class="${param.menu == 'riwayat' ? 'on' : ''}">Riwayat Sewa</a>
                    <a href="<c:url value='/ukuran'/>" class="${param.menu == 'ukuran' ? 'on' : ''}">Ukuran Saya</a>
                    <a href="<c:url value='/profil'/>" class="${param.menu == 'profil' ? 'on' : ''}">Profil</a>
                    <a href="<c:url value='/keluar'/>">Keluar</a>
                </c:when>

                <%-- Menu Admin --%>
                <c:when test="${sessionScope.peran == 'Admin'}">
                    <a href="<c:url value='/admin'/>" class="${param.menu == 'admin' ? 'on' : ''}">Pesanan</a>
                    <a href="<c:url value='/admin/produk'/>" class="${param.menu == 'produk' ? 'on' : ''}">Kelola Pakaian</a>
                    <a href="<c:url value='/admin/transaksi'/>" class="${param.menu == 'transaksi' ? 'on' : ''}">Transaksi</a>
                    <a href="<c:url value='/keluar'/>">Keluar</a>
                </c:when>

                <%-- Belum login --%>
                <c:otherwise>
                    <a href="<c:url value='/login'/>" class="${param.menu == 'login' ? 'on' : ''}">Masuk</a>
                    <a href="<c:url value='/daftar'/>" class="${param.menu == 'daftar' ? 'on' : ''}">Daftar</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </header>

    <main>
        <%-- Pesan dari controller: "pesan" = berhasil (hijau), "galat" = gagal (kuning) --%>
        <c:if test="${not empty pesan}"><div class="alert ok"><c:out value="${pesan}"/></div></c:if>
        <c:if test="${not empty galat}"><div class="alert warn"><c:out value="${galat}"/></div></c:if>
