/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "CTHoaDon")
@NamedQueries({
    @NamedQuery(name = "CTHoaDon.findAll", query = "SELECT c FROM CTHoaDon c"),
    @NamedQuery(name = "CTHoaDon.findByMahd", query = "SELECT c FROM CTHoaDon c WHERE c.cTHoaDonPK.mahd = :mahd"),
    @NamedQuery(name = "CTHoaDon.findByMasp", query = "SELECT c FROM CTHoaDon c WHERE c.cTHoaDonPK.masp = :masp"),
    @NamedQuery(name = "CTHoaDon.findBySoluong", query = "SELECT c FROM CTHoaDon c WHERE c.soluong = :soluong"),
    @NamedQuery(name = "CTHoaDon.findByDongia", query = "SELECT c FROM CTHoaDon c WHERE c.dongia = :dongia")})
public class CTHoaDon implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected CTHoaDonPK cTHoaDonPK;
    @Column(name = "soluong")
    private Integer soluong;
    
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Column(name = "dongia")
    private BigDecimal dongia;
    
    // ----- THÊM 2 DÒNG NÀY VÀO -----
    @Column(name = "mam")
    private Integer mam;

    @Column(name = "mas")
    private Integer mas;
    // -------------------------------
   @JoinColumns({
        @JoinColumn(name = "masp", referencedColumnName = "masp", insertable = false, updatable = false),
        @JoinColumn(name = "mam", referencedColumnName = "mam", insertable = false, updatable = false),
        @JoinColumn(name = "mas", referencedColumnName = "mas", insertable = false, updatable = false)})
    @ManyToOne(optional = false)
    private CTSanPham cTSanPham;

    public CTHoaDon() {
    }

    public CTHoaDon(CTHoaDonPK cTHoaDonPK) {
        this.cTHoaDonPK = cTHoaDonPK;
    }

    public CTHoaDon(int mahd, int masp) {
        this.cTHoaDonPK = new CTHoaDonPK(mahd, masp);
    }

    public CTHoaDonPK getCTHoaDonPK() {
        return cTHoaDonPK;
    }

    public void setCTHoaDonPK(CTHoaDonPK cTHoaDonPK) {
        this.cTHoaDonPK = cTHoaDonPK;
    }

    public Integer getSoluong() {
        return soluong;
    }

    public void setSoluong(Integer soluong) {
        this.soluong = soluong;
    }

    public BigDecimal getDongia() {
        return dongia;
    }

    public void setDongia(BigDecimal dongia) {
        this.dongia = dongia;
    }

    public CTSanPham getCTSanPham() {
        return cTSanPham;
    }

    public void setCTSanPham(CTSanPham cTSanPham) {
        this.cTSanPham = cTSanPham;
    }
    

    // ----- THÊM 4 HÀM NÀY VÀO -----
    public Integer getMam() {
        return mam;
    }

    public void setMam(Integer mam) {
        this.mam = mam;
    }

    public Integer getMas() {
        return mas;
    }

    public void setMas(Integer mas) {
        this.mas = mas;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (cTHoaDonPK != null ? cTHoaDonPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CTHoaDon)) {
            return false;
        }
        CTHoaDon other = (CTHoaDon) object;
        if ((this.cTHoaDonPK == null && other.cTHoaDonPK != null) || (this.cTHoaDonPK != null && !this.cTHoaDonPK.equals(other.cTHoaDonPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.CTHoaDon[ cTHoaDonPK=" + cTHoaDonPK + " ]";
    }
    
}
