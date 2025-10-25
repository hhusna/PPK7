package com.polstat.perpustakaan.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "peminjaman")
public class Peminjaman {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buku_id", nullable = false)
    private Book book;

    @Getter
    @Column(nullable = false)
    private LocalDate tanggalPinjam;
    @Getter
    @Setter
    private LocalDate tanggalKembali;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPeminjaman status;

    private int jumlahHariTelat;
}
