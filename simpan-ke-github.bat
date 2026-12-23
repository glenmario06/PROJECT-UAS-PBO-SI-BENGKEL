@echo off
cd /d "%~dp0"
where git >nul 2>nul || (echo Git belum terpasang. Unduh di https://git-scm.com lalu jalankan lagi. & pause & exit /b 1)
git remote get-url origin >nul 2>nul && goto kirim
echo Buat dulu repositori kosong di https://github.com/new (tanpa README).
set /p URL=Tempel alamat repositori, contoh https://github.com/nama/SIBengkel.git : 
git remote add origin "%URL%" || (pause & exit /b 1)
:kirim
git push -u origin main && (echo Berhasil. Commit hari-1 sampai hari-5 sudah ada di GitHub.) || (echo Gagal. Periksa alamat repositori dan login GitHub. & git remote remove origin)
pause
