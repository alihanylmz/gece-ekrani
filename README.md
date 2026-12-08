# Gece Ekranı

Bebek odası için TV ekranı: tam ekran sakin video, üstünde bebeğin kartı (adı, kaç günlük olduğu, günün fotoğrafı, annesine günlük not).

- `docs/` → web ekranı (GitHub Pages). `index.html` = TV, `yonetim.html` = telefondan yönetim
- `supabase/kurulum.sql` → veritabanı ve kapalı fotoğraf deposu
- `android/` → Android TV kabuk uygulaması (sadece web ekranını açar)

Bu depoda **kişisel veri yoktur**. Ad, doğum tarihi, fotoğraflar ve notlar Supabase'te, sadece izinli e-postaların görebileceği şekilde durur.

## Kurulum

### 1. Supabase (5 dk)
1. supabase.com → hesap aç → **New project** (bölge: Frankfurt / eu-central).
2. **Authentication → Users → Add user → Create new user**: e-posta + şifre gir, "Auto confirm" işaretli olsun.
3. **Authentication → Sign In / Providers**: "Allow new users to sign up" kapat.
4. **SQL Editor → New query**: `supabase/kurulum.sql` içeriğini yapıştır, en alttaki `SENIN_EPOSTAN` yerine 2. adımdaki e-postayı yaz → **Run**.
5. **Project Settings → API**: `Project URL` ve `anon public` anahtarını `docs/config.js` içine yaz.

### 2. Telefon
`https://<kullanıcı>.github.io/gece-ekrani/yonetim.html` → giriş yap → adı, doğum tarihini, fotoğrafları, notları ve müzikleri gir.

### 3. Vestel Android TV
1. TV'de **Ayarlar → Cihaz Tercihleri → Güvenlik ve Kısıtlamalar → Bilinmeyen kaynaklar** (Downloader'a izin ver).
2. Play Store'dan **Downloader** uygulamasını kur.
3. Downloader'a şu adresi yaz: `https://github.com/<kullanıcı>/gece-ekrani/releases/latest/download/gece-ekrani.apk` → kur.
4. Ana ekranda **Gece Ekranı** → ilk açılışta bir kez kumandayla giriş yap. Sonra hep otomatik başlar.

### Kumanda
| Tuş | İş |
|---|---|
| OK / Menü / Kırmızı | TV ayarları (görüntü, müzik, sesler, süreler) |
| ▶ sağ ok | Sıradaki şarkı |
| ◀ sol ok | Sıradaki görüntü |
| ▲ ▼ | Müzik sesi (müzik kapalıysa doğa sesi) |
| Yeşil | Kartı gizle/göster |
| Sarı | Ekranı karart (ses devam) |
| Geri ×2 | Çıkış |

## Nasıl çalışır
- **Görüntü:** YouTube'dan müziksiz şömine / yağmur / orman videoları, tam ekran, kendi doğa sesiyle.
- **Müzik:** Yönetim sayfasından yüklediğin ses dosyaları (ninni / klasik / caz), karışık sırayla; istersen 30-90 dk sonra yavaşça susar.
- **Fotoğraf ve not:** O güne tarihli varsa o çıkar; yoksa havuzdan rastgele (havuzdaki her şey bir kez çıkmadan tekrar etmez).

## Güncelleme
- Ekranın kendisi: `docs/` değişip GitHub'a gönderilince TV ~30 dk içinde, video değişirken kendini yeniler (`docs/surum.json` içindeki sürümü artır).
- Fotoğraf / not / video: yönetim sayfasından, TV ~20 dk içinde alır.
