<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value=""/></jsp:include>
<div class="card"><h1>Terjadi kesalahan</h1><p><c:out value="${pesanGalat}"/></p><a class="btn" href="<c:url value='/'/>">Kembali ke katalog</a></div>
<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
