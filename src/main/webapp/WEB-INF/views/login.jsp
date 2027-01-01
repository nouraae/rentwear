<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="rentwear.config.Tampilan"%>

<jsp:include page="/WEB-INF/views/layout/header.jsp">
    <jsp:param name="menu" value="login"/>
</jsp:include>

<div class="card card-body" style="max-width:420px;margin:0 auto">
    <h1 class="h3 mb-3">Masuk</h1>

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
          action="<%= request.getContextPath() %>/login"
          class="bar d-flex flex-column gap-3">

        <label>Email
            <input class="form-control"
                   type="email"
                   name="email"
                   required>
        </label>

        <label>Kata sandi
            <input class="form-control"
                   type="password"
                   name="kataSandi"
                   required>
        </label>

        <button class="btn btn-primary" type="submit">
            Masuk
        </button>
    </form>

    <p class="text-muted small mt-3">
        Belum punya akun?
        <a href="<%= request.getContextPath() %>/daftar">Daftar</a>
    </p>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>