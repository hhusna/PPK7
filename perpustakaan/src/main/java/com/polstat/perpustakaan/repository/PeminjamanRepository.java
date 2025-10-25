package com.polstat.perpustakaan.repository;

import com.polstat.perpustakaan.entity.Book;
import com.polstat.perpustakaan.entity.Peminjaman;
import com.polstat.perpustakaan.entity.StatusPeminjaman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface PeminjamanRepository extends JpaRepository<Peminjaman, Long> {
    Optional<Peminjaman> findByBookAndStatus(Book book, StatusPeminjaman status);
}
