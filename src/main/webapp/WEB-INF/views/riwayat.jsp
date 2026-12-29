<%--
    Document   : riwayat
    Author     : Neila (daftar riwayat), Tiara (form bayar)
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.*, rentwear.config.Tampilan, rentwear.model.DataPengembalian"%>
<%--
    HALAMAN RIWAYAT SEWA (FR-11) di alamat "/riwayat".
    Data dari SewaController: "daftar" = pesanan milik pelanggan yang login.
    Tiap pesanan menampilkan: status (garis langkah), isi, total, pembayaran, form bayar, tombol batal.
    Form bayar (multipart, ada unggah bukti transfer) dikirim ke POST /sewa/bayar?id=.. (PembayaranController), batal ke POST /sewa/batal?id=..
--%>
<%
    String base = request.getContextPath();
    List<Map<String, Object>> daftar = Tampilan.daftar(request.getAttribute("daftar"));

    // Urutan status untuk garis langkah (status DIBATALKAN tidak punya garis langkah)
    List<String> langkah = Arrays.asList("MENUNGGU_PEMBAYARAN", "DIPESAN", "SEDANG_DISEWA", "DIKEMBALIKAN");
    String[] label = {"Bayar", "Dipesan", "Disewa", "Selesai"};
%>
<jsp:include page="/WEB-INF/views/layout/header.jsp"><jsp:param name="menu" value="riwayat"/></jsp:include>

<h1 class="h3 mb-3">Riwayat Sewa</h1>

<% for (Map<String, Object> s : daftar) {
       String status = (String) s.get("status");
       int idx = langkah.indexOf(status);   // posisi status di urutan langkah (-1 bila tidak ada)
       Map<String, Object> transaksi = Tampilan.peta(s.get("transaksi"));
       String warna = "DIKEMBALIKAN".equals(status) ? "success" : "DIBATALKAN".equals(status) ? "danger" : "warning"; %>
    <div class="card card-body mb-3">
        <%-- Judul + label status --%>
        <div class="d-flex justify-content-between">
            <b>Pesanan #<%= s.get("id") %></b>
            <span class="badge rounded-pill text-bg-<%= warna %>"><%= Tampilan.h(s.get("statusLabel")) %></span>
        </div>

        <%-- Garis langkah: langkah sebelum posisi sekarang = "done", langkah sekarang = "now" --%>
        <% if (idx >= 0) { %>
            <ol class="steps">
                <% for (int i = 0; i < label.length; i++) { %>
                    <li class="<%= i < idx ? "done" : i == idx ? "now" : "" %>"><%= label[i] %></li>
                <% } %>
            </ol>
        <% } %>

        <%-- Periode dan isi pesanan --%>
        <div class="text-muted small"><%= s.get("mulai") %> s.d. <%= s.get("selesai") %> (<%= s.get("durasi") %> hari)</div>
        <p>
            <% for (Map<String, Object> i : Tampilan.daftar(s.get("items"))) { %>
                <%= Tampilan.h(i.get("nama")) %> (<%= Tampilan.h(i.get("ukuran")) %>) x<%= i.get("jumlah") %><br>
            <% } %>
        </p>
        <div class="fw-semibold text-primary">Total Rp<%= Tampilan.rupiah(s.get("total")) %></div>

        <%-- Rincian pengembalian (FR-14), muncul setelah admin mencatat pakaian kembali --%>
        <% DataPengembalian kembali = (DataPengembalian) s.get("pengembalian");
           if (kembali != null) { %>
            <div class="small border rounded p-2 my-2">
                Dikembalikan <%= kembali.getTglKembali() %> &middot; Kondisi: <%= kembali.tampilkanKondisi() %><br>
                Denda telat (<%= kembali.hitungHariTelat() %> hari): Rp<%= Tampilan.rupiah(kembali.hitungDendaTelat()) %><br>
                Biaya kerusakan: Rp<%= Tampilan.rupiah(kembali.hitungBiayaKerusakan()) %><br>
                <b>Tagihan tambahan: Rp<%= Tampilan.rupiah(kembali.hitungTotalBiaya()) %></b>
            </div>
        <% } %>

        <%-- Info pembayaran (muncul bila sudah ada transaksi) + link struk --%>
        <% if (transaksi != null) { %>
            <div class="text-muted small">
                Pembayaran: <%= Tampilan.h(transaksi.get("metode")) %> &middot;
                <span class="badge rounded-pill text-bg-<%= "LUNAS".equals(transaksi.get("status")) ? "success" : "warning" %>"><%= Tampilan.h(transaksi.get("statusLabel")) %></span>
                <a class="btn btn-sm btn-outline-secondary" href="<%= base %>/transaksi/struk?id=<%= transaksi.get("id") %>">Struk</a>
            </div>
        <% } %>

        <%-- Form bayar: hanya saat status MENUNGGU_PEMBAYARAN (FR-12) --%>
        <% if ("MENUNGGU_PEMBAYARAN".equals(status)) { %>
            <%-- enctype multipart karena ada unggahan file bukti transfer. Kolom yang tampil mengikuti metode (lihat script di bawah). --%>
            <form method="post" enctype="multipart/form-data" action="<%= base %>/sewa/bayar?id=<%= s.get("id") %>" class="bar form-bayar d-flex flex-wrap gap-2 align-items-end mb-3" style="margin-top:10px">
                <label>Metode
                    <select name="metode" class="metode form-select">
                        <option value="DOMPET">Dompet digital</option>
                        <option value="TRANSFER">Transfer bank</option>
                    </select>
                </label>

                <%-- Dompet digital --%>
                <span class="grup-dompet d-flex flex-wrap gap-2">
                    <label>Penyedia<select class="form-select" name="penyedia"><option>GoPay</option><option>OVO</option><option>DANA</option></select></label>
                    <label>No. telepon<input class="form-control" name="noTelepon"></label>
                </span>

                <%-- Transfer bank --%>
                <span class="grup-transfer d-none flex-wrap gap-2">
                    <label>Nama bank<input class="form-control" name="namaBank" placeholder="BCA / BNI"></label>
                    <label>No. rekening<input class="form-control" name="noRekening"></label>
                    <label>Bukti transfer<input class="form-control" type="file" name="buktiTransfer" accept="image/*,.pdf"></label>
                </span>

                <button class="btn btn-primary" type="submit">Bayar</button>
            </form>
        <% } %>

        <%-- Tombol batal: hanya bila pesanan masih boleh dibatalkan (FR-10) --%>
        <% if (Boolean.TRUE.equals(s.get("dapatDibatalkan"))) { %>
            <form method="post" action="<%= base %>/sewa/batal?id=<%= s.get("id") %>" style="margin-top:8px"
                  onsubmit="return confirm('Batalkan pesanan #<%= s.get("id") %>?')">
                <button class="btn btn-sm btn-danger" type="submit">Batalkan</button>
            </form>
        <% } %>
    </div>
<% } %>

<% if (daftar.isEmpty()) { %><p class="text-muted small">Belum ada riwayat sewa.</p><% } %>

<%-- Tampilkan kolom sesuai metode: DOMPET (penyedia, no. telepon) atau TRANSFER (bank, rekening, bukti) --%>
<script>
    document.querySelectorAll('.form-bayar').forEach(function (f) {
        var pilih = f.querySelector('.metode');
        function atur() {
            var dompet = pilih.value === 'DOMPET';
            // d-flex = tampil, d-none = sembunyi (class Bootstrap)
            f.querySelector('.grup-dompet').classList.toggle('d-flex', dompet);
            f.querySelector('.grup-dompet').classList.toggle('d-none', !dompet);
            f.querySelector('.grup-transfer').classList.toggle('d-flex', !dompet);
            f.querySelector('.grup-transfer').classList.toggle('d-none', dompet);
        }
        pilih.addEventListener('change', atur);
        atur();
    });
</script>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
