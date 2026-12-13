package dao;

public class Projeto {
    private final int id;
    private final String titulo;
    private final String categoria;
    private final String descricao;
    private final String imagemUrl;
    private final boolean publicado;

    public Projeto(int id, String titulo, String categoria, String descricao, String imagemUrl, boolean publicado) {
        this.id = id;
        this.titulo = titulo;
        this.categoria = categoria;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;
        this.publicado = publicado;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public String getDescricao() { return descricao; }
    public String getImagemUrl() { return imagemUrl; }
    public boolean isPublicado() { return publicado; }
}
