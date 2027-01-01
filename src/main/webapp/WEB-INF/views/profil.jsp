<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>

<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="menu" value="profil"/>
</jsp:include>

<div class="card card-body" style="max-width:420px;margin:0 auto">
    <h1 class="h3 mb-3">Profil Saya</h1>

    <% if (request.getAttribute("galat") != null) { %>
        <div class="alert alert-danger">
            <%= Tampilan.h(request.getAttribute("galat")) %>
        </div>
    <% } %>

    <% if (request.getAttribute("pesan") != null) { %>
        <div class="alert alert-success">
            <%= Tampilan.h(request.getAttribute("pesan")) %>
        </div>
    <% } %>

    <form method="post"
          action="<%= request.getContextPath() %>/profil"
          class="bar d-flex flex-column gap-3">

        <label>Nama
            <input class="form-control"
                   type="text"
                   name="nama"
                   value="<%= Tampilan.h(session.getAttribute("nama")) %>"
                   required>
        </label>

        <label>Email
            <input class="form-control"
                   type="email"
                   value="<%= Tampilan.h(request.getAttribute("email")) %>"
                   disabled>
        </label>

        <label>Nomor telepon
            <input class="form-control"
                   type="tel"
                   name="noTelepon"
                   value="<%= Tampilan.h(request.getAttribute("noTelepon")) %>"
                   required>
        </label>

        <button class="btn btn-primary" type="submit">
            Simpan perubahan
        </button>
    </form>

    <a class="btn btn-outline-danger mt-3"
       href="<%= request.getContextPath() %>/keluar">
        Keluar
    </a>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>