package com.polstat.perpustakaan.dto;

import lombok.Getter;

@Getter
public class PeminjamanRequest {
    private Long buku_id;
    private String member_id;

    public PeminjamanRequest(Long buku_id, String member_id) {
        this.buku_id = buku_id;
        this.member_id = member_id;
    }
}
