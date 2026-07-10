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
public class CTHoaDonPK implements Serializable {

    @Basic(optional = false)
    @NotNull
    @Column(name = "mahd")
    private int mahd;
    @Basic(optional = false)
    @NotNull
    @Column(name = "masp")
    private int masp;

    public CTHoaDonPK() {
    }

    public CTHoaDonPK(int mahd, int masp) {
        this.mahd = mahd;
        this.masp = masp;
    }

    public int getMahd() {
        return mahd;
    }

    public void setMahd(int mahd) {
        this.mahd = mahd;
    }

    public int getMasp() {
        return masp;
    }

    public void setMasp(int masp) {
        this.masp = masp;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (int) mahd;
        hash += (int) masp;
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof CTHoaDonPK)) {
            return false;
        }
        CTHoaDonPK other = (CTHoaDonPK) object;
        if (this.mahd != other.mahd) {
            return false;
        }
        if (this.masp != other.masp) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "com.huit.G6_ClothesStore.entity.CTHoaDonPK[ mahd=" + mahd + ", masp=" + masp + " ]";
    }
    
}
