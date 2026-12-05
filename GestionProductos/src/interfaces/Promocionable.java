package interfaces;


import enums.TipoDescuento;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

/**
 *
 * @author kary_
 */
public interface Promocionable {
    double calcularPrecioConDescuento(double porcentaje, TipoDescuento tipo);
}
