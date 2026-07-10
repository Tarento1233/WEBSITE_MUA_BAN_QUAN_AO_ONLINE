/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "HoaDon")
@NamedQueries({
    @NamedQuery(name = "HoaDon.findAll", query = "SELECT h FROM HoaDon h"),
    @NamedQuery(name = "HoaDon.findByMahd", query = "SELECT h FROM HoaDon h WHERE h.mahd = :mahd"),
    @NamedQuery(name = "HoaDon.findByTongtien", query = "SELECT h FROM HoaDon h WHERE h.tongtien = :tongtien"),
    @NamedQuery(name = "HoaDon.findByNgaylap", query = "SELECT h FROM HoaDon h WHERE h.ngaylap = :ngaylap"),
    @NamedQuery(name = "HoaDon.findByDiachigiaohang", query = "SELECT h FROM HoaDon h WHERE h.diachigiaohang = :diachigiaohang"),
    @NamedQuery(name = "HoaDon.findByTinhtrang", query = "SELECT h FROM HoaDon h WHERE h.tinhtrang = :tinhtrang"),
    @NamedQuery(name = "HoaDon.findByDathanhtoan", query = "SELECT h FROM HoaDon h WHERE h.dathanhtoan = :dathanhtoan")})
public class HoaDon implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "mahd")
    private Integer mahd;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Column(name = "tongtien")
    private BigDecimal tongtien;
    @Column(name = "ngaylap")
    @Temporal(TemporalType.TIMESTAMP)
    private Date ngaylap;
    @Size(max = 100)
    @Column(name = "diachigiaohang")
    private String diachigiaohang;
    @Size(max = 50)
    @Column(name = "tinhtrang")
    private String tinhtrang;
    @Column(name = "dathanhtoan")
    private Boolean dathanhtoan;
    @JoinColumn(name = "magg", referencedColumnName = "magg")
    @ManyToOne
    private GiamGia magg;
    @JoinColumn(name = "matk", referencedColumnName = "matk")
    @ManyToOne(optional = false)
    private TaiKhoan matk;

    public HoaDon() {
    }

    public HoaDon(Integer mahd) {
        this.mahd = mahd;
    }

    public Integer getMahd() {
        return mahd;
    }

    public void setMahd(Integer mahd) {
        this.mahd = mahd;
    }

    public BigDecimal getTongtien() {
        return tongtien;
    }

    public void setTongtien(BigDecimal tongtien) {
        this.tongtien = tongtien;
    }

    public Date getNgaylap() {
        return ngaylap;
    }

    public void setNgaylap(Date ngaylap) {
        this.ngaylap = ngaylap;
    }

    public String getDiachigiaohang() {
        return diachigiaohang;
    }

    public void setDiachigiaohang(String diachigiaohang) {
        this.diachigiaohang = diachigiaohang;
    }

    public String getTinhtrang() {
        return tinhtrang;
    }

    public void setTinhtrang(String tinhtrang) {
        this.tinhtrang = tinhtrang;
    }

    public Boolean getDathanhtoan() {
        return dathanhtoan;
    }

    public void setDathanhtoan(Boolean dathanhtoan) {
        this.dathanhtoan = dathanhtoan;
    }

    public GiamGia getMagg() {
        return magg;
    }

    public void setMagg(GiamGia magg) {
        this.magg = magg;
    }

    public TaiKhoan getMatk() {
        return matk;
    }

    public void setMatk(TaiKhoan matk) {
        this.matk = matk;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (mahd != null ? mahd.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof HoaDon)) {
            return false;
        }
        HoaDon other = (HoaDon) object;
        if ((this.mahd == null && other.mahd != null) || (this.mahd != null && !this.mahd.equals(other.mahd))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.HoaDon[ mahd=" + mahd + " ]";
    }
    
}
