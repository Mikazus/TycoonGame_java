

## 1. Kelompok Inti \

### **Game.java**
Pusat kendali seluruh alur permainan.
- **Atribut Utama:**
    - `player`: Data pemain aktif.
    - `currentDay`: Menghitung hari berjalan.
    - `currentPhase`: Status fase (`PREPARATION`, `SELLING`, `SUMMARY`).
    - `dailyLog`: Kumpulan pesan aktivitas harian.
- **Metode Utama:**
    - `startSellingPhase()`: Menjalankan simulasi kedatangan pelanggan dan transaksi.
    - `saveGame()` / `loadGame()`: Menghubungkan ke Manager file.

### **Player.java**
Menyimpan profil dan pencapaian pemain.
- **Atribut Utama:**
    - `money`: Saldo saat ini.
    - `charms`: Daftar jimat yang dimiliki.
    - `restaurant`: Objek restoran milik pemain.
- **Metode Utama:**
    - `earnMoney(double)`: Menambah saldo.
    - `getCharmingEffect()`: Menghitung total bonus tip dari jimat.

---

## 2. Kelompok Restoran & Inventori

### **Restaurant.java**
Representasi fisik warung.
- **Atribut Utama:**
    - `kitchen`: Pengelola bahan dan menu.
    - `diningArea`: Pengelola kapasitas tempat duduk.
    - `masterMenu`: Daftar resep yang tersedia.

### **Kitchen.java**
Dapur pengolahan makanan.
- **Atribut Utama:**
    - `inventory`: Gudang stok bahan mentah.
    - `preparedMenu`: Menu yang harganya sudah diatur untuk hari ini.
- **Metode Utama:**
    - `cookItem(Menu)`: Mengurangi stok bahan sesuai resep.
    - `discardLeftovers()`: Membuang bahan sisa di akhir hari (kerugian).

### **Inventory.java**
Sistem manajemen stok bahan.
- **Atribut Utama:**
    - `ingredients`: Map yang memetakan nama bahan ke objek `Ingredient`.
- **Metode Utama:**
    - `addIngredient(Ingredient)`: Menambah stok.
    - `consume(String, double)`: Mengurangi stok saat memasak.

### **DiningArea.java**
Area pelayanan pelanggan.
- **Atribut Utama:**
    - `capacity`: Jumlah kursi maksimal.
    - `currentOccupancy`: Kursi yang sedang terisi.
- **Metode Utama:**
    - `seatCustomer(Customer)`: Memasukkan pelanggan ke warung.

---

## 3. Kelompok Produk & Penjualan

### **Ingredient.java**
Data bahan mentah.
- **Atribut:** `name`, `quantity`, `pricePerUnit`, `unit` (gr, ml, buah, dll).

### **Menu.java (Abstract)**
Kerangka resep dan harga jual.
- **Atribut:** `name`, `price`, `ingredients` (Map bahan yang dibutuhkan).
- **Sub-kelas:** `Food`, `Snack`, `Drink` (dengan turunan khusus seperti `CoffeeBased`).

### **Customer.java**
Simulasi perilaku pembeli.
- **Atribut:** `name`, `desiredOrder` (list menu yang ingin dibeli), `isRunaway` (flag kabur).
- **Metode Utama:**
    - `handleOutOfStock()`: Logika apakah pelanggan mau mengganti menu atau pergi jika stok habis.

### **Transaction.java**
Pencatatan keuangan per pesanan.
- **Atribut:** `order`, `amountPaid`, `tipAmount`, `isSuccessful`.
- **Metode Utama:**
    - `process()`: Menentukan apakah pelanggan membayar, memberi tip, atau kabur.

---

## 4. Kelompok Pendukung & UI

### **Charm.java (Abstract)**
Sistem buff/bonus permainan.
- **Jenis:** `Charming` (bonus tip), `Security` (cegah kabur), `Cleaner` (kurangi limbah).

### **GameEvent.java (Abstract)**
Simulasi kejadian tak terduga (bencana).
- **Contoh:** `RatAttackEvent` (stok dimakan tikus), `RunawayCustomerEvent`.

### **SaveLoadManager.java**
Menangani persistensi data ke `savegame.txt`.
- **Format:** Berbasis Key-Value (Contoh: `MONEY=150000`).

### **UI Components**
- **GameGUI**: Frame utama dengan `CardLayout`.
- **PrepPhasePanel**: UI belanja bahan dan atur harga.
- **SellPhasePanel**: UI animasi penjualan dan log transaksi.
- **SummaryPanel**: UI laporan rugi/laba harian.
- **UITheme**: Standarisasi warna, font, dan desain komponen Swing.
