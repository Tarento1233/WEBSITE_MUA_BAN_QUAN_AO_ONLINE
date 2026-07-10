/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "CTSanPham")
@NamedQueries({
    @NamedQuery(name = "CTSanPham.findAll", query = "SELECT c FROM CTSanPham c"),
    @NamedQuery(name = "CTSanPham.findByMasp", query = "SELECT c FROM CTSanPham c WHERE c.cTSanPhamPK.masp = :masp"),
    @NamedQuery(name = "CTSanPham.findByMam", query = "SELECT c FROM CTSanPham c WHERE c.cTSanPhamPK.mam = :mam"),
    @NamedQuery(name = "CTSanPham.findByLink", query = "SELECT c FROM CTSanPham c WHERE c.link = :link"),
    @NamedQuery(name = "CTSanPham.findByDongia", query = "SELECT c FROM CTSanPham c WHERE c.dongia = :dongia"),
    @NamedQuery(name = "CTSanPham.findBySoluong", query = "SELECT c FROM CTSanPham c WHERE c.soluong = :soluong"),
    @NamedQuery(name = "CTSanPham.findByMas", query = "SELECT c FROM CTSanPham c WHERE c.cTSanPhamPK.mas = :mas")})
public class CTSanPham implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected CTSanPhamPK cTSanPhamPK;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 100)
    @Column(name = "link")
    private String link;
    // @Max(value=?)  @Min(value=?)//if you know range of your decimal fields consider using these annotations to enforce field validation
    @Column(name = "dongia")
    private BigDecimal dongia;
    @Column(name = "soluong")
    private Integer soluong;
    @JoinColumn(name = "mam", referencedColumnName = "mam", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Mau mau;
    @JoinColumn(name = "masp", referencedColumnName = "masp", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private SanPham sanPham;
    @JoinColumn(name = "mas", referencedColumnName = "mas", insertable = false, updatable = false)
    @ManyToOne(optional = false)
    private Size1 size1;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "cTSanPham")
    private Collection<CTHoaDon> cTHoaDonCollection;

    public CTSanPham() {
    }

    public CTSanPham(CTSanPhamPK cTSanPhamPK) {
        this.cTSanPhamPK = cTSanPhamPK;
    }

    public CTSanPham(CTSanPhamPK cTSanPhamPK, String link) {
        this.cTSanPhamPK = cTSanPhamPK;
        this.link = link;
    }

    public CTSanPham(int masp, int mam, int mas) {
        this.cTSanPhamPK = new CTSanPhamPK(masp, mam, mas);
    }

    public CTSanPhamPK getCTSanPhamPK() {
        return cTSanPhamPK;
    }

    public void setCTSanPhamPK(CTSanPhamPK cTSanPhamPK) {
        this.cTSanPhamPK = cTSanPhamPK;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public BigDecimal getDongia() {
        return dongia;
    }

    public void setDongia(BigDecimal dongia) {
        this.dongia = dongia;
    }

    public Integer getSoluong() {
        return soluong;
    }

    public void setSoluong(Integer soluong) {
        this.soluong = soluong;
    }

    public Mau getMau() {
        return mau;
    }

    public void setMau(Mau mau) {
        this.mau = mau;
    }

    public SanPham getSanPham() {
        return sanPham;
    }

    public void setSanPham(SanPham sanPham) {
        this.sanPham = sanPham;
    }

    public Size1 getSize1() {
        return size1;
    }

    public void setSize1(Size1 size1) {
        this.size1 = size1;
    }

    public Collection<CTHoaDon> getCTHoaDonCollection() {
        return cTHoaDonCollection;
    }

    public void setCTHoaDonCollection(Collection<CTHoaDon> cTHoaDonCollection) {
        this.cTHoaDonCollection = cTHoaDonCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (cTSanPhamPK != null ? cTSanPhamPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CTSanPham)) {
            return false;
        }
        CTSanPham other = (CTSanPham) object;
        if ((this.cTSanPhamPK == null && other.cTSanPhamPK != null) || (this.cTSanPhamPK != null && !this.cTSanPhamPK.equals(other.cTSanPhamPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.CTSanPham[ cTSanPhamPK=" + cTSanPhamPK + " ]";
    }

    
    
}
