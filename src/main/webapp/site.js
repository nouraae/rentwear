// Tombol lihat / sembunyikan kata sandi pada semua kolom password
document.querySelectorAll('input[type=password]').forEach(i => {
  const w = document.createElement('span'); w.className = 'pw';
  i.parentNode.insertBefore(w, i); w.appendChild(i);
  const b = document.createElement('button');
  b.type = 'button'; b.className = 'pw-b ms'; b.textContent = 'visibility';
  b.setAttribute('aria-label', 'Tampilkan kata sandi');
  b.onclick = () => {
    const tampil = i.type === 'password';
    i.type = tampil ? 'text' : 'password';
    b.textContent = tampil ? 'visibility_off' : 'visibility';
    b.setAttribute('aria-label', tampil ? 'Sembunyikan kata sandi' : 'Tampilkan kata sandi');
  };
  w.appendChild(b);
});
