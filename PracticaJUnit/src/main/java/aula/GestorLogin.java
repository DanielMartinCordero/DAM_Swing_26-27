package aula;

public class GestorLogin {

    private String usuario;
    private String contrasena;
    private int intentosFallidos = 0;
    private boolean bloqueado = false;
    private boolean sesionIniciada = false;

    public GestorLogin(String usuario, String contrasena) {
        this.usuario = usuario;
        this.contrasena = contrasena;
    }

    public boolean login(String usuario, String contrasena) {
        if (bloqueado) {
            return false;
        }
        if (this.usuario.equals(usuario) && this.contrasena.equals(contrasena)) {
            intentosFallidos = 0;
            sesionIniciada = true;
            return true;
        }
        intentosFallidos++;
        if (intentosFallidos == 3) {
            bloqueado = true;
        }
        return false;
    }

    public void cerrarSesion() {
        sesionIniciada = false;
    }

    public boolean isSesionIniciada() {
        return sesionIniciada;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public int getIntentosFallidos() {
        return intentosFallidos;
    }
}
