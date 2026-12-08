require('dotenv').config();

const express = require('express');
const cors = require('cors');
const pool = require('./db');

if (!process.env.JWT_SECRET) {
  console.error('JWT_SECRET belum diisi. Salin .env.example menjadi .env lalu isi nilainya.');
  process.exit(1);
}

const app = express();
app.use(cors());
app.use(express.json());

const info = (req, res) =>
  res.json({
    success: true,
    message: 'Ternak API berjalan dan terhubung ke MySQL',
    endpoints: [
      'POST /api/v1/auth/register',
      'POST /api/v1/auth/login',
      'GET /api/v1/hewan',
      'GET /api/v1/hewan/:id',
      'POST /api/v1/hewan',
      'PUT /api/v1/hewan/:id',
      'DELETE /api/v1/hewan/:id',
    ],
  });
app.get('/', info);
app.get('/api/v1', info);

app.use('/api/v1/auth', require('./routes/auth'));
app.use('/api/v1/hewan', require('./routes/hewan'));

app.use((req, res) => {
  res.status(404).json({ success: false, message: `Endpoint ${req.method} ${req.originalUrl} tidak ada` });
});

// eslint-disable-next-line no-unused-vars
app.use((err, req, res, next) => {
  console.error(err);
  if (err.type === 'entity.parse.failed') {
    return res.status(400).json({ success: false, message: 'Body JSON tidak valid' });
  }
  res.status(500).json({ success: false, message: 'Terjadi kesalahan pada server' });
});

const PORT = Number(process.env.PORT || 3000);

pool
  .query('SELECT 1')
  .then(() => {
    // 0.0.0.0 supaya bisa diakses dari HP asli di jaringan WiFi yang sama
    const server = app.listen(PORT, '0.0.0.0', () => {
      console.log(`Server jalan di http://localhost:${PORT}/api/v1`);
      console.log(`Emulator Android: http://10.0.2.2:${PORT}/api/v1/`);
    });
    server.on('error', (err) => {
      if (err.code === 'EADDRINUSE') {
        console.error(`Port ${PORT} sudah dipakai. Kemungkinan server sudah jalan di terminal lain.`);
        console.error(`Tutup terminal itu dulu (Ctrl+C), atau cek: netstat -ano | findstr :${PORT}`);
      } else {
        console.error(err);
      }
      process.exit(1);
    });
  })
  .catch((err) => {
    console.error('Gagal konek ke MySQL. Pastikan MySQL di XAMPP sudah Start dan database sudah dibuat.');
    console.error(err.message);
    process.exit(1);
  });

// Untuk deploy ke Vercel
module.exports = app;
