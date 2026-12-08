const express = require('express');
const pool = require('../db');
const auth = require('../middleware/auth');

const router = express.Router();
router.use(auth);

const COLUMNS = 'id, nama, jenis, tanggal_lahir, harga, status, createdAt, updatedAt';
const STATUS = ['tersedia', 'terjual'];

function validate(body) {
  const { nama, jenis, tanggal_lahir, harga, status } = body || {};

  if (!nama || !String(nama).trim()) return { error: 'Nama hewan wajib diisi' };
  if (!jenis || !String(jenis).trim()) return { error: 'Jenis hewan wajib diisi' };

  const hargaNum = Number(harga);
  if (!Number.isInteger(hargaNum) || hargaNum < 0) return { error: 'Harga harus berupa angka bulat >= 0' };

  const statusVal = (status || 'tersedia').toLowerCase();
  if (!STATUS.includes(statusVal)) return { error: "Status harus 'tersedia' atau 'terjual'" };

  let tanggal = tanggal_lahir ? String(tanggal_lahir).trim() : null;
  if (tanggal && !/^\d{4}-\d{2}-\d{2}$/.test(tanggal)) {
    return { error: 'Format tanggal_lahir harus YYYY-MM-DD' };
  }

  return {
    value: {
      nama: String(nama).trim(),
      jenis: String(jenis).trim(),
      tanggal_lahir: tanggal || null,
      harga: hargaNum,
      status: statusVal,
    },
  };
}

async function findOwned(id, userId) {
  const [rows] = await pool.query(`SELECT ${COLUMNS} FROM hewan WHERE id = ? AND user_id = ?`, [id, userId]);
  return rows[0];
}

// GET /api/v1/hewan
router.get('/', async (req, res, next) => {
  try {
    const [rows] = await pool.query(
      `SELECT ${COLUMNS} FROM hewan WHERE user_id = ? ORDER BY id DESC`,
      [req.user.id]
    );
    res.json({ success: true, message: 'Berhasil mengambil data hewan', data: rows });
  } catch (err) {
    next(err);
  }
});

// GET /api/v1/hewan/:id
router.get('/:id', async (req, res, next) => {
  try {
    const hewan = await findOwned(req.params.id, req.user.id);
    if (!hewan) return res.status(404).json({ success: false, message: 'Data hewan tidak ditemukan' });
    res.json({ success: true, message: 'Berhasil mengambil detail hewan', data: hewan });
  } catch (err) {
    next(err);
  }
});

// POST /api/v1/hewan
router.post('/', async (req, res, next) => {
  try {
    const { error, value } = validate(req.body);
    if (error) return res.status(400).json({ success: false, message: error });

    const [result] = await pool.query(
      'INSERT INTO hewan (user_id, nama, jenis, tanggal_lahir, harga, status) VALUES (?, ?, ?, ?, ?, ?)',
      [req.user.id, value.nama, value.jenis, value.tanggal_lahir, value.harga, value.status]
    );
    const hewan = await findOwned(result.insertId, req.user.id);
    res.status(201).json({ success: true, message: 'Data hewan berhasil ditambahkan', data: hewan });
  } catch (err) {
    next(err);
  }
});

// PUT /api/v1/hewan/:id
router.put('/:id', async (req, res, next) => {
  try {
    const { error, value } = validate(req.body);
    if (error) return res.status(400).json({ success: false, message: error });

    const [result] = await pool.query(
      'UPDATE hewan SET nama = ?, jenis = ?, tanggal_lahir = ?, harga = ?, status = ? WHERE id = ? AND user_id = ?',
      [value.nama, value.jenis, value.tanggal_lahir, value.harga, value.status, req.params.id, req.user.id]
    );
    if (result.affectedRows === 0) {
      return res.status(404).json({ success: false, message: 'Data hewan tidak ditemukan' });
    }
    const hewan = await findOwned(req.params.id, req.user.id);
    res.json({ success: true, message: 'Data hewan berhasil diperbarui', data: hewan });
  } catch (err) {
    next(err);
  }
});

// DELETE /api/v1/hewan/:id
router.delete('/:id', async (req, res, next) => {
  try {
    const [result] = await pool.query('DELETE FROM hewan WHERE id = ? AND user_id = ?', [req.params.id, req.user.id]);
    if (result.affectedRows === 0) {
      return res.status(404).json({ success: false, message: 'Data hewan tidak ditemukan' });
    }
    res.json({ success: true, message: 'Data hewan berhasil dihapus' });
  } catch (err) {
    next(err);
  }
});

module.exports = router;
