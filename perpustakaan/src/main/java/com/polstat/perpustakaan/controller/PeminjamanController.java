package com.polstat.perpustakaan.controller;

import com.polstat.perpustakaan.dto.PeminjamanRequest;
import com.polstat.perpustakaan.dto.PeminjamanResponse;
import com.polstat.perpustakaan.service.PeminjamanService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/peminjaman")
@RequiredArgsConstructor
public class PeminjamanController {

    private final PeminjamanService peminjamanService;

    // Endpoint untuk meminjam buku
    @PostMapping
    public ResponseEntity<PeminjamanResponse> pinjamBuku(@RequestBody PeminjamanRequest request) {
        PeminjamanResponse response = peminjamanService.pinjamBuku(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Endpoint untuk mengembalikan buku
    @PutMapping("/{id}/pengembalian")
    public ResponseEntity<PeminjamanResponse> pengembalianBuku(@PathVariable("id") Long idPeminjaman) {
        PeminjamanResponse response = peminjamanService.pengembalianBuku(idPeminjaman);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // Endpoint untuk mendapatkan detail peminjaman
    @GetMapping("/{id}")
    public ResponseEntity<PeminjamanResponse> getPeminjaman(@PathVariable("id") Long idPeminjaman) {
        PeminjamanResponse response = peminjamanService.getPeminjamanById(idPeminjaman);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}