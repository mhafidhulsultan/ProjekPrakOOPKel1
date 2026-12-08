"use strict";
const $ = (selector, parent = document) => parent.querySelector(selector);
const modal = $("#modal");
const main = $("#main");
const navHeader = $("#top");
const notice = $("#notice");
const money = new Intl.NumberFormat("id-ID", {style: "currency", currency: "IDR", maximumFractionDigits: 0});
const clock = new Intl.DateTimeFormat("id-ID", {day:"numeric", month:"short", year:"numeric", hour:"2-digit", minute:"2-digit"});
const labels = {katalog:"Katalog", keranjang:"Keranjang", pesanan:"Pesanan", riwayat:"Riwayat", inventaris:"Inventaris", transaksi:"Transaksi", aktivitas:"Aktivitas", masuk:"Masuk", daftar:"Daftar"};
const icons = {katalog:"grid", keranjang:"bag", pesanan:"box", riwayat:"receipt", inventaris:"grid", transaksi:"receipt", aktivitas:"log"};
const customerPages = ["katalog","keranjang","pesanan","riwayat"];
const adminPages = ["inventaris","transaksi","aktivitas"];
let state = {user:null};
let page = "masuk";
let query = "", category = "", sort = "default", adminQuery = "";
let timer, busy = false, opener = null;
let loginName = "";
const entities = {"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"};
const e = value => String(value == null ? "" : value).replace(/[&<>"']/g, c => entities[c]);
const icon = name => `<svg class="icon" aria-hidden="true" focusable="false"><use href="#i-${name}"></use></svg>`;
const price = value => money.format(value);
const date = value => clock.format(new Date(value));
const isAdmin = () => Boolean(state.user && state.user.role === "ADMIN");
const countCart = () => (state.cart || []).reduce((sum, item) => sum + item.quantity, 0);
const product = id => (state.products || []).find(item => item.id === id);
const inCart = id => ((state.cart || []).find(item => item.id === id) || {}).quantity || 0;
const pages = () => !state.user ? ["masuk","daftar"] : (isAdmin() ? adminPages : customerPages);

function brand() {
    return `<a class="wordmark" href="#${pages()[0]}" aria-label="Mamat Gunshop, beranda">
      <span class="brand-mark"><img src="/assets/mark.png" alt=""></span><span class="brand-type"><strong>MAMAT</strong><small>GUNSHOP</small></span></a>`;
}
function iconButton(action, name, label, id="", extra="", disabled=false) {
    return `<button type="button" class="icon-btn ${extra}" data-act="${action}" data-id="${e(id)}"
      aria-label="${e(label)}" title="${e(label)}"${disabled ? " disabled" : ""}>${icon(name)}</button>`;
}
function userHeader() {
    if (!state.user) {
        navHeader.innerHTML = `<div class="wrap header-inner">${brand()}<span class="header-end header-note">${icon("grid")} Katalog inventaris</span></div>`;
        return;
    }
    const nav = pages().map(p => {
        const badge = p === "keranjang" && countCart() ? `<span class="nav-count">${countCart()}</span>` : "";
        return `<a href="#${p}" class="${page === p ? "active" : ""}" ${page === p ? 'aria-current="page"' : ""}>${icon(icons[p])}${labels[p]}${badge}</a>`;
    }).join("");
    const initials = state.user.name.split(/\s+/).filter(Boolean).slice(0,2).map(w => w[0]).join("").toUpperCase();
    navHeader.innerHTML = `<div class="wrap header-inner signed">${brand()}<nav aria-label="Navigasi utama">${nav}</nav>
      <div class="header-end"><span class="identity" title="${e(state.user.name)}"><span class="avatar">${e(initials)}</span>
      <span class="identity-text">${e(state.user.name)}</span></span>${iconButton("logout","exit","Keluar")}</div></div>`;
}
function field(label, name, type="text", options={}) {
    const input = `<input type="${type}" name="${name}" ${options.id ? `id="${options.id}"` : ""}
      value="${e(options.value || "")}" placeholder="${e(options.placeholder || "")}" autocomplete="${options.autocomplete || "off"}"
      ${options.readonly ? "readonly" : ""} ${type === "number" ? `min="${options.min == null ? 0 : options.min}" ${options.max == null ? "" : `max="${options.max}"`} step="1"` : ""}
      ${type === "password" ? 'maxlength="128"' : 'maxlength="160"'} required>`;
    if (type === "password") {
        return `<div class="field"><label for="${options.id}">${e(label)}</label><div class="pwd">${input}
        <button class="icon-btn" type="button" data-act="password" aria-label="Tampilkan kata sandi" aria-pressed="false">${icon("eye")}</button></div></div>`;
    }
    return `<label class="field"><span>${e(label)}</span>${input}</label>`;
}
function renderAuth() {
    const register = page === "daftar";
    const demo = `<div class="demo-heading">Isi akun demo</div><div class="demo-actions">
      <button type="button" class="demo-choice" data-act="demo" data-id="customer">${icon("user")} Pelanggan</button>
      <button type="button" class="demo-choice" data-act="demo" data-id="admin">${icon("admin")} Admin</button></div>`;
    const photo = `<div class="auth-art">
      <div class="art-caption"><div class="eyebrow">Praktikum PBO</div><h2>Inventaris</h2>
      <p>Katalog dan stok item</p></div></div>`;
    main.innerHTML = `<div class="wrap auth-layout">${photo}<section class="auth-panel"><div class="auth-box">
      <div class="eyebrow">Akun ${register ? "pelanggan" : "toko"}</div><h1>${register ? "Buat akun." : "Selamat datang."}</h1>
      <p class="sub">${register ? "Daftar untuk menyimpan keranjang dan melihat riwayat belanjamu." : "Masuk untuk melihat katalog atau mengelola toko."}</p>
      <form data-form="${register ? "register" : "login"}">${register ? field("Nama lengkap","name","text",{autocomplete:"name",placeholder:"Nama lengkapmu"}) : ""}
      ${field("Nama pengguna","username","text",{autocomplete:"username",placeholder:"Nama pengguna",value:register ? "" : loginName})}
      ${field("Kata sandi","password","password",{id:"password",autocomplete:register ? "new-password" : "current-password",placeholder:register ? "Minimal 4 karakter" : "Masukkan kata sandi"})}
      ${register ? field("Ulangi kata sandi","confirm","password",{id:"confirm",autocomplete:"new-password",placeholder:"Ulangi kata sandi"}) : ""}
      <p class="form-error" role="alert"></p><button class="btn primary wide" type="submit">${register ? "Buat akun" : "Masuk"}</button></form>
      <p class="switch-auth">${register ? 'Sudah punya akun? <a class="text-link" href="#masuk">Masuk</a>' : 'Belum punya akun? <a class="text-link" href="#daftar">Buat akun</a>'}</p>
      ${register ? "" : demo}</div></section></div>`;
}
function searchBox(id, value, hint) {
    return `<label class="search">${icon("search")}<input id="${id}" type="search" aria-label="${e(hint)}" placeholder="${e(hint)}" value="${e(value)}"></label>`;
}
function selectBox(id, options, value, label) {
    return `<span class="select-wrap"><select id="${id}" name="${id}" aria-label="${e(label)}">${options.map(([key, text]) =>
        `<option value="${e(key)}" ${key === value ? "selected" : ""}>${e(text)}</option>`).join("")}</select>${icon("chevron")}</span>`;
}
function imageTag(p) {
    return `<img src="/assets/products/${encodeURIComponent(p.id)}.jpg" alt="${e(p.name + ", " + p.variant)}" decoding="async">`;
}
function empty(title, text, symbol, link="") {
    return `<div class="empty">${icon(symbol)}<h3>${e(title)}</h3><p>${e(text)}</p>${link}</div>`;
}
function catalogButton() { return '<a href="#katalog" class="btn primary">Lihat katalog</a>'; }
function card(p) {
    const remaining = p.quantity - inCart(p.id);
    const qty = p.quantity === 0 ? '<span class="small out">Habis</span>' : "";
    return `<article class="product-card"><button type="button" class="photo" data-act="detail" data-id="${e(p.id)}" aria-label="Lihat ${e(p.name)}">${imageTag(p)}</button>
      <div class="card-info"><div class="row-between"><span class="type">${e(p.category)}</span>${qty}</div>
      <h3><button type="button" data-act="detail" data-id="${e(p.id)}">${e(p.name)}</button></h3><p class="variant">${e(p.variant)}</p>
      <div class="price-line"><strong class="price">${price(p.price)}</strong>
      ${iconButton("add","plus",remaining > 0 ? "Tambah "+p.name+" ke keranjang" : "Stok tersedia sudah habis",p.id,"card-add",remaining <= 0)}</div></div></article>`;
}
function catalogResults() {
    const match = state.products.filter(p => (!category || p.category === category) && [p.name,p.variant,p.category,p.id].join(" ").toLocaleLowerCase("id").includes(query.trim().toLocaleLowerCase("id")));
    if (sort === "low") match.sort((a,b) => a.price-b.price);
    if (sort === "high") match.sort((a,b) => b.price-a.price);
    if (sort === "name") match.sort((a,b) => a.name.localeCompare(b.name,"id"));
    $("#result-count").textContent = `${match.length} produk`;
    $("#cards").innerHTML = match.length ? match.map(card).join("") : empty("Produk tidak ditemukan","Coba kata kunci atau kategori lain.","search",
        '<button class="btn" data-act="reset-filter">Reset filter</button>');
}
function renderCatalog() {
    const featured = product("ID-001");
    const hero = featured ? `<section class="hero" aria-label="Produk pilihan"><div class="hero-copy"><div class="eyebrow">Pilihan katalog</div>
      <h1>${e(featured.name)}</h1><p class="hero-spec">${e(featured.variant)}</p>
      <button class="btn light" data-act="detail" data-id="${e(featured.id)}">Lihat produk</button></div></section>` : "";
    const categories = [...new Set(state.products.map(p => p.category))];
    if (category && !categories.includes(category)) category = "";
    main.innerHTML = `<div class="wrap">${hero}<section class="collection"><div class="section-head">
      <h2>Katalog inventaris <small id="result-count" aria-live="polite"></small></h2>${searchBox("search",query,"Cari item…")}</div>
      <div class="filter-row"><div class="filters" aria-label="Kategori produk">${["",...categories].map(c =>
        `<button class="pill ${category === c ? "selected" : ""}" data-act="filter" data-id="${e(c)}" aria-pressed="${category === c}">${e(c || "Semua")}</button>`).join("")}</div>
      ${selectBox("sort",[["default","Urutan katalog"],["low","Harga terendah"],["high","Harga tertinggi"],["name","Nama A–Z"]],sort,"Urutkan produk")}</div>
      <div id="cards" class="product-grid"></div></section></div>`;
    catalogResults();
}
function pageHeading(title, sub, action="") {
    return `<div class="page-header"><div><div class="eyebrow">${isAdmin() ? "Panel admin" : "Akun pelanggan"}</div><h1 class="page-title">${e(title)}</h1><p class="sub">${e(sub)}</p></div>${action}</div>`;
}
function stepper(id, n, max) {
    return `<div class="stepper">${iconButton("decrement","minus","Kurangi jumlah",id,"",n <= 1)}<output>${n}</output>
      ${iconButton("increment","plus","Tambah jumlah",id,"",n >= max)}</div>`;
}
function renderCart() {
    const header = pageHeading("Keranjang",`${countCart()} unit dalam keranjangmu.`);
    if (!state.cart.length) {
        main.innerHTML = `<div class="wrap page">${header}${empty("Keranjang masih kosong","Item yang dipilih dari katalog akan muncul di sini.","bag",catalogButton())}</div>`;
        return;
    }
    const rows = state.cart.map(p => {
        const live = product(p.id);
        return `<div class="cart-row"><div class="thumb">${imageTag(p)}</div><div><h3>${e(p.name)}</h3>
        <p class="small muted">${e(p.variant)}</p><strong class="small">${price(p.price)}</strong>
        ${!live || live.quantity < p.quantity ? '<p class="small out">Stok berubah. Sesuaikan keranjang.</p>' : ""}</div>
        ${stepper(p.id,p.quantity,live ? live.quantity : 0)}${iconButton("remove","trash","Hapus "+p.name,p.id,"remove")}</div>`;
    }).join("");
    const stockOk = state.cart.every(p => product(p.id) && product(p.id).quantity >= p.quantity);
    main.innerHTML = `<div class="wrap page">${header}<div class="checkout-layout"><section class="panel">
      <div class="panel-head"><h2>Produk pilihan</h2><button class="btn" data-act="clear">Kosongkan</button></div>${rows}</section>
      <aside class="panel"><h2>Ringkasan belanja</h2><div class="summary-line"><span>Total</span><strong>${price(state.total)}</strong></div>
      <button class="btn primary wide" data-act="checkout" ${stockOk ? "" : "disabled"}>Pilih pembayaran</button></aside></div></div>`;
}
function reloadButton() { return `<button class="btn" data-act="refresh">${icon("reload")} Muat ulang</button>`; }
function itemsList(items) {
    return `<ul class="plain-list">${items.map(p => `<li><span>${e(p.name)} <span class="muted">× ${p.quantity}</span></span><strong>${price(p.quantity*p.price)}</strong></li>`).join("")}</ul>`;
}
function renderOrders() {
    const history = page === "riwayat";
    const title = history ? "Riwayat belanja" : isAdmin() ? "Transaksi" : "Pesanan saya";
    const sub = history ? "Invoice tersedia setelah admin menerima pesanan." : isAdmin() ? "Periksa pesanan dan terbitkan invoice pelanggan." : "Pantau persetujuan dan detail pesananmu.";
    const orders = [...state.orders].reverse();
    let visible = orders;
    if (history) visible = orders.filter(o => state.invoices.some(i => i.order === o.id));
    const rows = visible.map(o => {
        const receipt = history ? state.invoices.find(i => i.order === o.id) : null;
        return `<article class="panel order"><div class="row-between"><div><h3>${e(receipt ? receipt.id : o.id)}</h3>
        <span class="muted small">${e(date(receipt ? receipt.date : o.date))} · ${e(isAdmin() ? o.customer : o.method)}</span></div>
        <span class="status ${o.accepted ? "good" : ""}">${o.accepted ? "Diterima" : "Menunggu persetujuan"}</span></div>
        <div class="row-between"><p class="small">${e(o.items.map(p=>`${p.name} × ${p.quantity}`).join(", "))}</p><strong>${price(o.total)}</strong></div>
        <div class="order-actions">${receipt ? `<button class="btn" data-act="invoice" data-id="${e(receipt.id)}">${icon("receipt")} Lihat invoice</button>`
        : `<button class="btn" data-act="order-detail" data-id="${e(o.id)}">Detail pesanan</button>`}
        ${isAdmin() && !o.accepted ? `<button class="btn primary" data-act="accept" data-id="${e(o.id)}">Terima transaksi</button>` : ""}</div></article>`;
    }).join("");
    const blank = history ? empty("Belum ada invoice","Pesanan yang diterima admin akan muncul di sini.","receipt")
        : empty("Belum ada pesanan",isAdmin() ? "Pesanan pelanggan akan muncul di sini." : "Pesanan akan muncul setelah checkout.","box",isAdmin() ? "" : catalogButton());
    main.innerHTML = `<div class="wrap page">${pageHeading(title,sub,reloadButton())}<div class="order-list">${rows || blank}</div></div>`;
}
function inventoryRows() {
    const items = state.products.filter(p => [p.id,p.name,p.category,p.variant].join(" ").toLowerCase().includes(adminQuery.trim().toLowerCase()));
    const tbody = $("#inventory-body");
    tbody.innerHTML = items.length ? items.map(p => `<tr><td><strong>${e(p.name)}</strong><span class="small">${e(p.id)} · ${e(p.variant)}</span></td>
      <td>${e(p.category)}</td><td>${price(p.price)}</td><td>${p.quantity}</td><td class="right"><div class="table-actions">
      ${iconButton("edit","edit","Edit "+p.name,p.id)}${iconButton("delete","trash","Hapus "+p.name,p.id)}</div></td></tr>`).join("")
      : '<tr><td colspan="5">Tidak ada produk yang cocok.</td></tr>';
}
function renderInventory() {
    const stats = [["Produk",state.products.length],["Unit tersedia",state.products.reduce((a,p)=>a+p.quantity,0)],["Transaksi menunggu",state.orders.filter(o=>!o.accepted).length]];
    main.innerHTML = `<div class="wrap page">${pageHeading("Inventaris","Kelola kategori, harga, dan stok item.",`<button class="btn primary" data-act="new">${icon("plus")} Tambah produk</button>`)}
      <div class="stat-row">${stats.map(([label,n])=>`<div class="stat"><span>${label}</span><strong>${n}</strong></div>`).join("")}</div><section class="panel">
      <div class="panel-head"><h2>Daftar produk</h2>${searchBox("admin-search",adminQuery,"Cari nama atau ID…")}</div>
      <div class="table-wrap"><table><thead><tr><th>Produk</th><th>Kategori</th><th>Harga</th><th>Stok</th><th class="right">Aksi</th></tr></thead><tbody id="inventory-body"></tbody></table></div></section></div>`;
    inventoryRows();
}
function renderActivity() {
    const table = `<div class="panel table-wrap"><table><thead><tr><th>Waktu</th><th>Akun</th><th>Kategori</th><th>Aktivitas</th></tr></thead>
      <tbody>${state.logs.map(l=>`<tr><td>${e(date(l.date))}</td><td>${e(l.actor)}</td><td>${e(l.category)}</td><td><strong>${e(l.action)}</strong>${e(l.detail)}</td></tr>`).join("")}</tbody></table></div>`;
    main.innerHTML = `<div class="wrap page">${pageHeading("Log aktivitas","Riwayat akses dan perubahan pada toko.",reloadButton())}${state.logs.length ? table : empty("Belum ada aktivitas","Aktivitas akun akan muncul di sini.","log")}</div>`;
}
function render() {
    let target = location.hash.slice(1);
    if (!pages().includes(target)) target = pages()[0];
    const changed = page !== target;
    page = target;
    if (location.hash !== "#"+page) history.replaceState(null,"","#"+page);
    document.title = `${labels[page]} · Mamat Gunshop`;
    userHeader();
    if (!state.user) renderAuth();
    else if (page==="katalog") renderCatalog();
    else if (page==="keranjang") renderCart();
    else if (page==="inventaris") renderInventory();
    else if (page==="aktivitas") renderActivity();
    else renderOrders();
    if (changed) {
        window.scrollTo(0,0);
        main.focus({preventScroll:true});
    }
}
function showModal(title, content) {
    if (!modal.open) opener = document.activeElement;
    modal.innerHTML = `<div class="dialog-content"><div class="dialog-top"><h2 id="modal-title">${e(title)}</h2>
      ${iconButton("close","x","Tutup dialog")}</div>${content}</div>`;
    if (!modal.open) {
        if (typeof modal.showModal === "function") modal.showModal();
        else modal.setAttribute("open","");
    }
    const first = $("input:not([readonly]), select",modal);
    (first || $("[data-act=close]",modal)).focus();
}
function closeModal() {
    if (typeof modal.close === "function" && modal.open) modal.close();
    else modal.removeAttribute("open");
    if (opener && document.contains(opener)) opener.focus({preventScroll:true});
    opener = null;
}
function buttons(label, kind="primary") {
    return `<p class="form-error" role="alert"></p><div class="dialog-actions">
      <button type="button" class="btn" data-act="close">Batal</button><button type="submit" class="btn ${kind}">${e(label)}</button></div>`;
}
function showProduct(p) {
    if (!p) return;
    const available = Math.max(0,p.quantity-inCart(p.id));
    showModal(p.name,`<div class="photo detail-photo">${imageTag(p)}</div><div class="type">${e(p.category)}</div>
      <p class="sub">${e(p.variant)} · ${p.quantity} unit tersedia</p><strong class="price">${price(p.price)}</strong>
      ${available ? `<form data-form="cart-add" data-id="${e(p.id)}"><div class="summary-line"><label for="detail-qty">Jumlah</label>
      <input id="detail-qty" class="qty-input" type="number" name="quantity" min="1" max="${available}" step="1" value="1" required></div>
      <p class="form-error" role="alert"></p><button type="submit" class="btn primary wide">${icon("bag")} Tambah ke keranjang</button></form>`
      : `<p class="sub">${p.quantity ? "Seluruh stok sudah ada di keranjangmu." : "Stok produk ini habis."}</p>`}`);
}
function receiptMarkup(invoice) {
    const order = state.orders.find(o => o.id === invoice.order);
    if (!order) return;
    const rows = order.items.map(p => `<tr><td><strong>${e(p.name)}</strong><span class="muted small">${e(p.variant)}</span></td>
      <td>${p.quantity}</td><td class="right">${price(p.quantity*p.price)}</td></tr>`).join("");
    showModal(invoice.id,`<section class="invoice-sheet"><div class="type">Mamat Gunshop</div><h3>Invoice pembelian</h3>
      <dl class="invoice-meta"><div><dt>Pelanggan</dt><dd>${e(order.customer)}</dd></div>
      <div><dt>Diterbitkan</dt><dd>${e(date(invoice.date))}</dd></div><div><dt>Transaksi</dt><dd>${e(order.id)}</dd></div>
      <div><dt>Pembayaran</dt><dd>${e(order.method)}</dd></div></dl><table><thead><tr><th>Produk</th><th>Unit</th>
      <th class="right">Subtotal</th></tr></thead><tbody>${rows}</tbody></table>
      <div class="summary-line"><span>Total bayar</span><strong>${price(order.total)}</strong></div>
      <button class="btn primary wide" data-act="print">Cetak invoice</button></section>`);
}
function showCheckout() {
    if (!state.cart.length) return;
    showModal("Pilih pembayaran",`<form data-form="checkout">
      <p class="sub">Pilih metode untuk transaksi demo ini.</p><div class="payment-choices">
      ${[["QRIS","QRIS"],["BANK","Transfer bank"],["COD","Bayar di tempat (COD)"]].map(([key,label],i)=>
        `<label><input type="radio" name="method" value="${key}" ${i===0 ? "checked" : ""}>${label}</label>`).join("")}</div>
      <div class="field" id="bank-field" hidden><label for="bank">Bank tujuan</label>
      ${selectBox("bank",["BNI","BCA","BRI","Mandiri"].map(b=>[b,b]),"BNI","Bank tujuan")}</div>
      <div class="summary-line"><span>Total pesanan</span><strong>${price(state.total)}</strong></div>${buttons("Buat pesanan")}</form>`);
}
function showProductForm(p) {
    showModal(p ? "Edit produk" : "Tambah produk",`<form data-form="${p ? "product-edit" : "product-create"}" data-id="${e(p ? p.id : "")}">
      ${field("ID item","id","text",{value:p ? p.id : "",placeholder:"ID-007",readonly:Boolean(p)})}
      ${field("Nama item","name","text",{value:p ? p.name : "",placeholder:"Nama item"})}
      <div class="fields-pair">${field("Kategori","category","text",{value:p ? p.category : "",placeholder:"Kategori"})}
      ${field("Kaliber","variant","text",{value:p ? p.variant : "",placeholder:"Kaliber"})}</div>
      <div class="fields-pair">${field("Harga (Rp)","price","number",{value:p ? String(p.price) : "",min:0})}
      ${field("Stok","quantity","number",{value:p ? String(p.quantity) : "0",max:2147483647})}</div>${buttons("Simpan produk")}</form>`);
}
function confirmAction(title, message, action, id, label, kind="primary") {
    showModal(title,`<form data-form="${action}" data-id="${e(id)}"><p class="sub">${e(message)}</p>${buttons(label,kind)}</form>`);
}
function toast(message,failed=false) {
    clearTimeout(timer);
    notice.textContent = message;
    notice.className = failed ? "show error" : "show";
    timer = setTimeout(()=>{ notice.textContent = ""; notice.className = ""; },4200);
}
function request(action, values) {
    // XMLHttpRequest is also available inside the JavaFX WebView.
    return new Promise((resolve, reject) => {
        const call = new XMLHttpRequest();
        call.open(values ? "POST" : "GET", "/api/" + action);
        if (values) {
            call.setRequestHeader("X-Mamat-Request", "1");
            call.setRequestHeader("Content-Type", "application/x-www-form-urlencoded;charset=UTF-8");
        }
        call.onload = () => {
            let data;
            try { data = JSON.parse(call.responseText); }
            catch { reject(new Error("Jawaban server tidak dapat dibaca.")); return; }
            if (call.status >= 200 && call.status < 300) {
                resolve(data);
                return;
            }
            if (call.status === 401) {
                state = {user:null};
                if (modal.open) closeModal();
                render();
            }
            reject(new Error(data.error || "Aksi belum berhasil."));
        };
        call.onerror = () => reject(new Error("Koneksi ke aplikasi terputus."));
        call.send(values ? new URLSearchParams(values).toString() : null);
    });
}
async function refresh(manual=false) {
    if (busy) return;
    busy = true;
    try {
        state = await request("state");
        render();
        if (manual) toast("Data sudah diperbarui.");
    } catch (err) {
        if (!state.user) {
            main.innerHTML = `<div class="wrap page">${empty("Aplikasi belum terhubung","Pastikan terminal proyek masih terbuka, lalu coba lagi.","reload",'<button class="btn" data-act="refresh">Coba lagi</button>')}</div>`;
        }
        toast(err.message,true);
    } finally { busy = false; }
}
const messages = {register:"Akun berhasil dibuat. Silakan masuk.",logout:"Kamu sudah keluar.", "cart-add":"Produk ditambahkan ke keranjang.",
    "cart-set":"Jumlah diperbarui.", "cart-remove":"Produk dihapus dari keranjang.","cart-clear":"Keranjang dikosongkan.",
    checkout:"Pesanan dikirim ke admin.","product-create":"Produk ditambahkan.","product-edit":"Perubahan disimpan.",
    "product-delete":"Produk dihapus.","order-accept":"Transaksi diterima. Invoice pelanggan sudah terbit."};
async function change(action,values,form=null) {
    if (busy) return;
    busy = true;
    const submit = form && $("button[type=submit]",form);
    if (submit) submit.disabled = true;
    const errorBox = form && $(".form-error",form);
    if (errorBox) errorBox.textContent = "";
    try {
        state = await request(action,values);
        if (modal.open) closeModal();
        if (action === "register") {
            loginName = values.username;
            history.replaceState(null,"","#masuk");
        } else if (action === "login" || action === "logout") {
            loginName = "";
            query = ""; category = ""; sort = "default"; adminQuery = "";
            history.replaceState(null,"","#"+pages()[0]);
        } else if (action === "checkout") {
            history.replaceState(null,"","#pesanan");
        }
        render();
        if (messages[action]) toast(messages[action]);
        else if (action === "login") { clearTimeout(timer); notice.textContent = ""; notice.className = ""; }
    } catch (err) {
        if (errorBox && document.contains(errorBox)) errorBox.textContent = err.message;
        else toast(err.message,true);
    } finally {
        if (submit) submit.disabled = false;
        busy = false;
    }
}
document.addEventListener("click",event=>{
    if (event.target.closest(".skip-link")) {
        event.preventDefault();
        main.focus();
        return;
    }
    const button = event.target.closest("[data-act]");
    if (!button || button.disabled) return;
    const action = button.dataset.act, id = button.dataset.id || "";
    const p = product(id);
    switch (action) {
        case "close": closeModal(); break;
        case "refresh": refresh(true); break;
        case "demo": {
            const form = $('form[data-form="login"]');
            form.elements.username.value = id;
            form.elements.password.value = id === "admin" ? "admin123" : "cust123";
            $(".form-error",form).textContent = "";
            $("button[type=submit]",form).focus();
            break;
        }
        case "password": {
            const input = $("input",button.parentElement);
            const show = input.type === "password";
            input.type = show ? "text" : "password";
            button.setAttribute("aria-label",show ? "Sembunyikan kata sandi" : "Tampilkan kata sandi");
            button.setAttribute("aria-pressed",String(show));
            break;
        }
        case "logout": change("logout",{}); break;
        case "filter":
            category = id;
            document.querySelectorAll("[data-act=filter]").forEach(b=>{
                b.classList.toggle("selected",b.dataset.id === category);
                b.setAttribute("aria-pressed",String(b.dataset.id === category));
            });
            catalogResults(); break;
        case "reset-filter": query = ""; category = ""; sort = "default"; renderCatalog(); $("#search").focus(); break;
        case "detail": showProduct(p); break;
        case "add": change("cart-add",{id,quantity:"1"}); break;
        case "increment": case "decrement":
            change("cart-set",{id,quantity:String(inCart(id)+(action==="increment" ? 1 : -1))}); break;
        case "remove": confirmAction("Hapus item?","Hapus produk ini dari keranjangmu?","cart-remove",id,"Hapus","danger"); break;
        case "clear": confirmAction("Kosongkan keranjang?","Semua item di keranjang akan dihapus.","cart-clear","","Kosongkan","danger"); break;
        case "checkout": showCheckout(); break;
        case "print": window.print(); break;
        case "new": showProductForm(null); break;
        case "edit": if (p) showProductForm(p); break;
        case "delete": if (p) confirmAction("Hapus produk?",`Hapus ${p.name} dari katalog?`,"product-delete",id,"Hapus","danger"); break;
        case "accept": confirmAction("Terima transaksi?",`Terbitkan invoice untuk ${id}?`,"order-accept",id,"Terima transaksi"); break;
        case "order-detail": {
            const order = state.orders.find(o=>o.id===id);
            if (order) showModal(order.id,`<p class="sub">${e(order.customer)} · ${e(date(order.date))}</p><p>${e(order.method)}</p>${itemsList(order.items)}
            <div class="summary-line"><span>Total</span><strong>${price(order.total)}</strong></div>`);
            break;
        }
        case "invoice": {
            const invoice = state.invoices.find(i=>i.id===id);
            if (invoice) receiptMarkup(invoice);
            break;
        }
    }
});
document.addEventListener("submit",event=>{
    const form = event.target.closest("form[data-form]");
    if (!form) return;
    event.preventDefault();
    if (!form.reportValidity()) return;
    const values = Object.fromEntries(new FormData(form).entries());
    if (form.dataset.id) values.id = form.dataset.id;
    const action = form.dataset.form;
    if (action === "register" && (values.password !== values.confirm || values.password.length < 4)) {
        $(".form-error",form).textContent = values.password !== values.confirm ? "Kedua kata sandi belum sama." : "Kata sandi minimal 4 karakter.";
        return;
    }
    delete values.confirm;
    change(action,values,form);
});
document.addEventListener("input",evt=>{
    if (evt.target.id === "search") { query = evt.target.value; catalogResults(); }
    if (evt.target.id === "admin-search") { adminQuery = evt.target.value; inventoryRows(); }
});
document.addEventListener("change",evt=>{
    if (evt.target.id === "sort") { sort = evt.target.value; catalogResults(); }
    if (evt.target.name === "method") $("#bank-field").hidden = evt.target.value !== "BANK";
});
document.addEventListener("error",evt=>{
    const img = evt.target;
    if (!(img instanceof HTMLImageElement)) return;
    const parent = img.parentElement;
    if (parent) {
        parent.classList.add("no-photo");
        parent.innerHTML = `${icon("box")}<span class="small muted">Foto belum tersedia</span>`;
    }
},true);
modal.addEventListener("click",evt=>{
    if (evt.target !== modal) return;
    const rect = modal.getBoundingClientRect();
    if (evt.clientX < rect.left || evt.clientX > rect.right || evt.clientY < rect.top || evt.clientY > rect.bottom) closeModal();
});
modal.addEventListener("cancel",evt=>{evt.preventDefault();closeModal();});
window.addEventListener("hashchange",()=>{if (modal.open) closeModal(); render();});
window.addEventListener("focus",()=>{
    if (state.user && !modal.open && ["pesanan","riwayat","transaksi","aktivitas"].includes(page)) refresh();
});
refresh();
