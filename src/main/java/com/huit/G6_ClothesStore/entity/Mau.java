/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.util.Collection;

/**
 *
 * @author Admin
 */
@Entity
@Table(name = "mau")
@NamedQueries({
    @NamedQuery(name = "Mau.findAll", query = "SELECT m FROM Mau m"),
    @NamedQuery(name = "Mau.findByMam", query = "SELECT m FROM Mau m WHERE m.mam = :mam"),
    @NamedQuery(name = "Mau.findByTenm", query = "SELECT m FROM Mau m WHERE m.tenm = :tenm")})
public class Mau implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "mam")
    private Integer mam;
    @Size(max = 20)
    @Column(name = "tenm")
    private String tenm;
    @OneToMany(cascade = CascadeType.ALL, mappedBy = "mau")
    private Collection<CTSanPham> cTSanPhamCollection;

    public Mau() {
    }

    public Mau(Integer mam) {
        this.mam = mam;
    }

    public Integer getMam() {
        return mam;
    }

    public void setMam(Integer mam) {
        this.mam = mam;
    }

    public String getTenm() {
        return tenm;
    }

    public void setTenm(String tenm) {
        this.tenm = tenm;
    }

    public Collection<CTSanPham> getCTSanPhamCollection() {
        return cTSanPhamCollection;
    }

    public void setCTSanPhamCollection(Collection<CTSanPham> cTSanPhamCollection) {
        this.cTSanPhamCollection = cTSanPhamCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (mam != null ? mam.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Mau)) {
            return false;
        }
        Mau other = (Mau) object;
        if ((this.mam == null && other.mam != null) || (this.mam != null && !this.mam.equals(other.mam))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.Mau[ mam=" + mam + " ]";
    }
    
}
