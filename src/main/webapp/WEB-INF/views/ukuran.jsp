<%--
    Document   : ukuran
    Author     : 
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>
<%-- HALAMAN UKURAN SAYA (FR-08). Form dikirim ke POST /ukuran (AuthController). Tabel di bawah = acuan ukuran (Tabel 2.2 proposal). --%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="ukuran"/></jsp:include>

<div class="card card-body" style="max-width:520px;margin:0 auto">
    <h1 class="h3 mb-3">Ukuran Saya</h1>
    <p class="text-muted small">Isi sekali (dalam cm). Sistem memakainya untuk merekomendasikan ukuran dan memfilter katalog.</p>

    <form method="post" action="<%= request.getContextPath() %>/ukuran" class="bar d-flex flex-wrap gap-2 align-items-end mb-3">
        <label>Tinggi badan<input class="form-control" type="number" step="0.1" name="tinggi" required></label>
        <label>Lingkar dada<input class="form-control" type="number" step="0.1" name="dada" required></label>
        <label>Lingkar pinggang<input class="form-control" type="number" step="0.1" name="pinggang" required></label>
        <label>Lingkar pinggul<input class="form-control" type="number" step="0.1" name="pinggul" required></label>
        <button class="btn btn-primary" type="submit">Simpan</button>
    </form>

    <%-- Tabel acuan ukuran (cm) --%>
    <table class="rincian table table-sm mt-3">
        <tr><th>Ukuran</th><th>Dada</th><th>Pinggang</th><th>Pinggul</th></tr>
        <tr><td>S</td>  <td>80-84</td> <td>62-66</td> <td>86-90</td></tr>
        <tr><td>M</td>  <td>85-88</td> <td>67-70</td> <td>91-94</td></tr>
        <tr><td>L</td>  <td>89-92</td> <td>71-76</td> <td>95-98</td></tr>
        <tr><td>XL</td> <td>93-98</td> <td>77-82</td> <td>99-104</td></tr>
    </table>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
