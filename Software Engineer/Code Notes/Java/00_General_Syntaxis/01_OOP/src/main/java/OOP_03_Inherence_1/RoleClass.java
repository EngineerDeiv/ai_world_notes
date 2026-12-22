package OOP_03_Inherence_1;

import java.math.BigDecimal;


public abstract class RoleClass {
    protected String roleNombre;
    protected BigDecimal salario;
    
    public RoleClass (String roleNombre, BigDecimal salario ) {
        this.roleNombre = roleNombre;
        this.salario = salario;
    }
    // Lectura del nombre y el salario del rol.
    public String getNombreRole() {
        return roleNombre;
    }

    public BigDecimal getSalario() {
        return salario;
    }
    
    public abstract String realizarTarea();
}
