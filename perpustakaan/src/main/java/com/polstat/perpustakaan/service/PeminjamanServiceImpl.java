package com.polstat.perpustakaan.service;

import com.polstat.perpustakaan.dto.PeminjamanRequest;
import com.polstat.perpustakaan.dto.PeminjamanResponse;
import com.polstat.perpustakaan.entity.Book;
import com.polstat.perpustakaan.entity.Member;
import com.polstat.perpustakaan.entity.Peminjaman;
import com.polstat.perpustakaan.entity.StatusPeminjaman;
import com.polstat.perpustakaan.repository.BookRepository;
import com.polstat.perpustakaan.repository.MemberRepository;
import com.polstat.perpustakaan.repository.PeminjamanRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class PeminjamanServiceImpl implements PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;

    private static final int durasi_pinjam_hari = 7;

    @Override
    @Transactional
    public PeminjamanResponse pinjamBuku(PeminjamanRequest request) {
        // 1. Mencari Member dan Buku dari database
        Member member = findMemberById(request.getMember_id());
        Book book = bookRepository.findById(request.getBuku_id())
                .orElseThrow(() -> new EntityNotFoundException
                        ("Buku dengan ID " + request.getBuku_id() + " tidak ditemukan."));

        // 2. Validasi: Memeriksan apakah buku sedang dipinjam orang lain
        peminjamanRepository.findByBookAndStatus(book, StatusPeminjaman.sedang_dipinjam)
                .ifPresent(p -> {
                    throw new IllegalStateException
                            ("Buku '" + book.getTitle() + "' saat ini sedang tidak tersedia atau sedang dipinjam.");
                });

        // 3. Jika validasi berhasil, buat record peminjaman baru
        Peminjaman peminjaman = Peminjaman.builder()
                .member(member)
                .book(book)
                .tanggalPinjam(LocalDate.now())
                .status(StatusPeminjaman.sedang_dipinjam)
                .jumlahHariTelat(0)
                .build();

        // 4. Simpan record baru ke database
        Peminjaman savedPeminjaman = peminjamanRepository.save(peminjaman);

        // 5. Konversi hasil simpan ke format DTO Response untuk dikirim ke client
        return convertToResponse(savedPeminjaman);
    }

    @Override
    @Transactional
    public PeminjamanResponse pengembalianBuku(Long idPeminjaman) {
        // 1. Cari data peminjaman yang akan dikembalikan
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new EntityNotFoundException
                        ("Data peminjaman dengan ID " + idPeminjaman + " tidak ditemukan"));

        // 2. Validasi: Memeriksa apakah buku sudah pernah dikembalikan sebelumnya
        if (peminjaman.getStatus() == StatusPeminjaman.sudah_dikembalikan) {
            throw new IllegalStateException
                    ("Peminjaman ini sudah diselesaikan pada tanggal " + peminjaman.getTanggalKembali());
        }

        // 3. Update atribut peminjaman
        LocalDate tanggalKembali = LocalDate.now();
        peminjaman.setTanggalKembali(tanggalKembali);
        peminjaman.setStatus(StatusPeminjaman.sudah_dikembalikan);

        // 4. Menghitung keterlambatan
        LocalDate seharusnyaKembali = peminjaman.getTanggalPinjam().plusDays(durasi_pinjam_hari);
        long selisihHari = ChronoUnit.DAYS.between(seharusnyaKembali, tanggalKembali);
        if (selisihHari > 0) {
            peminjaman.setJumlahHariTelat((int) selisihHari);
        } else {
            peminjaman.setJumlahHariTelat(0);
        }

        // 5. Simpan perubahan ke database
        Peminjaman updatedPeminjaman = peminjamanRepository.save(peminjaman);

        return convertToResponse(updatedPeminjaman);
    }

    @Override
    @Transactional(readOnly = true)
    public PeminjamanResponse getPeminjamanById(Long idPeminjaman) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new EntityNotFoundException
                        ("Data peminjaman dengan ID " + idPeminjaman + " tidak ditemukan"));
        return convertToResponse(peminjaman);
    }

    // Helper method untuk mencari member (menangani konversi String ke Long)
    private Member findMemberById(String memberIdString) {
        Long memberId;
        try {
            memberId = Long.parseLong(memberIdString);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID member harus berupa format angka yang valid.");
        }
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member dengan ID " + memberId + " tidak ditemukan."));
    }

    // Helper method untuk mengonversi Entity Peminjaman ke DTO PeminjamanResponse
    private PeminjamanResponse convertToResponse(Peminjaman peminjaman) {
        return PeminjamanResponse.builder()
                .idPeminjaman(peminjaman.getId())
                .idMember(peminjaman.getMember().getId())
                .namaMember(peminjaman.getMember().getName())
                .idBook(peminjaman.getBook().getId())
                .judulBuku(peminjaman.getBook().getTitle())
                .tanggalPinjam(peminjaman.getTanggalPinjam())
                .tanggalKembali(peminjaman.getTanggalKembali())
                .status(peminjaman.getStatus().name())
                .jumlahHariTelat(peminjaman.getJumlahHariTelat())
                .build();
    }
}