package com.polstat.perpustakaan.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class PeminjamanResponse {
    private Long idPeminjaman;
    private Long idBook;
    private Long idMember;
    private String namaMember;
    private String judulBuku;
    private LocalDate tanggalPinjam;
    private LocalDate tanggalKembali;
    private String status;
    private int jumlahHariTelat;
}
