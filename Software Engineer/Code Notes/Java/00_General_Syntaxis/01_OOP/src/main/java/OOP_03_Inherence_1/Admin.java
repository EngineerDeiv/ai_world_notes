/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package OOP_03_Inherence_1;

import java.math.BigDecimal;

public class Admin extends RoleClass {
        
        public Admin(String roleNombre, BigDecimal salario) {
            super(roleNombre, salario);
        }
        
        @Override
        public String realizarTarea(){
           return "Ordena y dirije a todos";
        }  
}
