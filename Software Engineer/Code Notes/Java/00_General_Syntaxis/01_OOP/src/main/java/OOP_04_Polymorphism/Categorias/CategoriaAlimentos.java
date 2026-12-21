/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package OOP_04_Polymorphism.Categorias;

import java.math.BigDecimal;

public class CategoriaAlimentos implements Categorias {
    @Override 
    public BigDecimal obtenerImporteBase() {
        return BigDecimal.valueOf(5000);
    }

    @Override
    public String obtenerNombreCategoria() {
        return "ALIMENTOS";
    }
}
