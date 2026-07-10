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
@Table(name = "Quyen")
@NamedQueries({
    @NamedQuery(name = "Quyen.findAll", query = "SELECT q FROM Quyen q"),
    @NamedQuery(name = "Quyen.findByMaquyen", query = "SELECT q FROM Quyen q WHERE q.maquyen = :maquyen"),
    @NamedQuery(name = "Quyen.findByTenquyen", query = "SELECT q FROM Quyen q WHERE q.tenquyen = :tenquyen")})
public class Quyen implements Serializable {

    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "maquyen")
    private Integer maquyen;
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 50)
    @Column(name = "tenquyen")
    private String tenquyen;
    @OneToMany(mappedBy = "maquyen")
    private Collection<TaiKhoan> taiKhoanCollection;

    public Quyen() {
    }

    public Quyen(Integer maquyen) {
        this.maquyen = maquyen;
    }

    public Quyen(Integer maquyen, String tenquyen) {
        this.maquyen = maquyen;
        this.tenquyen = tenquyen;
    }

    public Integer getMaquyen() {
        return maquyen;
    }

    public void setMaquyen(Integer maquyen) {
        this.maquyen = maquyen;
    }

    public String getTenquyen() {
        return tenquyen;
    }

    public void setTenquyen(String tenquyen) {
        this.tenquyen = tenquyen;
    }

    public Collection<TaiKhoan> getTaiKhoanCollection() {
        return taiKhoanCollection;
    }

    public void setTaiKhoanCollection(Collection<TaiKhoan> taiKhoanCollection) {
        this.taiKhoanCollection = taiKhoanCollection;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (maquyen != null ? maquyen.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Quyen)) {
            return false;
        }
        Quyen other = (Quyen) object;
        if ((this.maquyen == null && other.maquyen != null) || (this.maquyen != null && !this.maquyen.equals(other.maquyen))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.Quyen[ maquyen=" + maquyen + " ]";
    }
    
}
