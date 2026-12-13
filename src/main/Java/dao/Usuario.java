package dao;

public class Usuario {
    private int id;
    private String usuario;
    private String senha;

    public Usuario(int id, String usuario) {
        this.id = id;
        this.usuario = usuario;
    }
    // Getters e Setters
    public int getId() { return id; }
    public String getUsuario() { return usuario; }
}
