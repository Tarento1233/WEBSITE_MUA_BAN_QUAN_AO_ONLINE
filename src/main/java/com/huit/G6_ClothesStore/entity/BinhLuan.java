/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "BinhLuan")
@NamedQueries({
    @NamedQuery(name = "BinhLuan.findAll", query = "SELECT b FROM BinhLuan b"),
    @NamedQuery(name = "BinhLuan.findByMatk", query = "SELECT b FROM BinhLuan b WHERE b.binhLuanPK.matk = :matk"),
    @NamedQuery(name = "BinhLuan.findByMasp", query = "SELECT b FROM BinhLuan b WHERE b.binhLuanPK.masp = :masp"),
    @NamedQuery(name = "BinhLuan.findBySosao", query = "SELECT b FROM BinhLuan b WHERE b.sosao = :sosao"),
    @NamedQuery(name = "BinhLuan.findByMota", query = "SELECT b FROM BinhLuan b WHERE b.mota = :mota"),
    @NamedQuery(name = "BinhLuan.findByNgay", query = "SELECT b FROM BinhLuan b WHERE b.ngay = :ngay")})
public class BinhLuan implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected BinhLuanPK binhLuanPK;
    @Column(name = "sosao")
    private Integer sosao;
    @Size(max = 200)
    @Column(name = "mota")
    private String mota;
    @Column(name = "ngay")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngay;
    @JoinColumn(name = "masp", referencedColumnName = "masp", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private SanPham sanPham;
    @JoinColumn(name = "matk", referencedColumnName = "matk", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private TaiKhoan taiKhoan;

    public BinhLuan() {
    }

    public BinhLuan(BinhLuanPK binhLuanPK) {
        this.binhLuanPK = binhLuanPK;
    }

    public BinhLuan(int matk, int masp) {
        this.binhLuanPK = new BinhLuanPK(matk, masp);
    }

    public BinhLuanPK getBinhLuanPK() {
        return binhLuanPK;
    }

    public void setBinhLuanPK(BinhLuanPK binhLuanPK) {
        this.binhLuanPK = binhLuanPK;
    }

    public Integer getSosao() {
        return sosao;
    }

    public void setSosao(Integer sosao) {
        this.sosao = sosao;
    }

    public String getMota() {
        return mota;
    }

    public void setMota(String mota) {
        this.mota = mota;
    }

    public Date getNgay() {
        return ngay;
    }

    public void setNgay(Date ngay) {
        this.ngay = ngay;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public TaiKhoan getTaiKhoan() {
        return taiKhoan;
    }

    public void setTaiKhoan(TaiKhoan taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (binhLuanPK != null ? binhLuanPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof BinhLuan)) {
            return false;
        }
        BinhLuan other = (BinhLuan) object;
        if ((this.binhLuanPK == null && other.binhLuanPK != null) || (this.binhLuanPK != null && !this.binhLuanPK.equals(other.binhLuanPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.BinhLuan[ binhLuanPK=" + binhLuanPK + " ]";
    }
    
}
