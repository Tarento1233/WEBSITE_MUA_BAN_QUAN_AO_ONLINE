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
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Collection;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "LoaiSp")
@NamedQueries({
    @NamedQuery(name = "LoaiSp.findAll", query = "SELECT l FROM LoaiSp l"),
    @NamedQuery(name = "LoaiSp.findByMaloai", query = "SELECT l FROM LoaiSp l WHERE l.maloai = :maloai"),
    @NamedQuery(name = "LoaiSp.findByTenloai", query = "SELECT l FROM LoaiSp l WHERE l.tenloai = :tenloai")})
public class LoaiSp implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "maloai")
    private Integer maloai;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tenloai")
    private String tenloai;
    @OneToMany(mappedBy = "maloai")
    private Collection<SanPham> sanPhamCollection;

    public LoaiSp() {
    }

    public LoaiSp(Integer maloai) {
        this.maloai = maloai;
    }

    public LoaiSp(Integer maloai, String tenloai) {
        this.maloai = maloai;
        this.tenloai = tenloai;
    }

    public Integer getMaloai() {
        return maloai;
    }

    public void setMaloai(Integer maloai) {
        this.maloai = maloai;
    }

    public String getTenloai() {
        return tenloai;
    }

    public void setTenloai(String tenloai) {
        this.tenloai = tenloai;
    }

    public Collection<SanPham> getSanPhamCollection() {
        return sanPhamCollection;
    }

    public void setSanPhamCollection(Collection<SanPham> sanPhamCollection) {
        this.sanPhamCollection = sanPhamCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (maloai != null ? maloai.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof LoaiSp)) {
            return false;
        }
        LoaiSp other = (LoaiSp) object;
        if ((this.maloai == null && other.maloai != null) || (this.maloai != null && !this.maloai.equals(other.maloai))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.LoaiSp[ maloai=" + maloai + " ]";
    }
    
}
