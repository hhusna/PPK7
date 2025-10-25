package com.polstat.perpustakaan.service;

import com.polstat.perpustakaan.dto.PeminjamanRequest;
import com.polstat.perpustakaan.dto.PeminjamanResponse;

public interface PeminjamanService {
    PeminjamanResponse pinjamBuku(PeminjamanRequest request);
    PeminjamanResponse pengembalianBuku(Long idPeminjaman);
    PeminjamanResponse getPeminjamanById(Long idPeminjaman);
}
