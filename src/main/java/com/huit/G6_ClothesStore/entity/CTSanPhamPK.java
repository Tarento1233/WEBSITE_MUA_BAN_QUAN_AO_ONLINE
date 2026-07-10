/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.huit.G6_ClothesStore.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

/**
 *
 * @author Admin
 */
@Embeddable
public class CTSanPhamPK implements Serializable {

    @Basic(optional = false)
    @NotNull
    @Column(name = "masp")
    private int masp;
    @Basic(optional = false)
    @NotNull
    @Column(name = "mam")
    private int mam;
    @Basic(optional = false)
    @NotNull
    @Column(name = "mas")
    private int mas;

    public CTSanPhamPK() {
    }

    public CTSanPhamPK(int masp, int mam, int mas) {
        this.masp = masp;
        this.mam = mam;
        this.mas = mas;
    }

    public int getMasp() {
        return masp;
    }

    public void setMasp(int masp) {
        this.masp = masp;
    }

    public int getMam() {
        return mam;
    }

    public void setMam(int mam) {
        this.mam = mam;
    }

    public int getMas() {
        return mas;
    }

    public void setMas(int mas) {
        this.mas = mas;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) masp;
        hash += (int) mam;
        hash += (int) mas;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CTSanPhamPK)) {
            return false;
        }
        CTSanPhamPK other = (CTSanPhamPK) object;
        if (this.masp != other.masp) {
            return false;
        }
        if (this.mam != other.mam) {
            return false;
        }
        if (this.mas != other.mas) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.CTSanPhamPK[ masp=" + masp + ", mam=" + mam + ", mas=" + mas + " ]";
    }
    
}
