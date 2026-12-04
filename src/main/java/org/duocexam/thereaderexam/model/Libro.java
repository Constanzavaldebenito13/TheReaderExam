package org.duocexam.thereaderexam.model;

public abstract class Libro {
    private String codigo;
    private String nombre;
    private String autor;
    private String editorial;
    private int stock;
    private EstadoLibro estado;
    private Cliente cliente;


        protected Libro(String codigo, String nombre, String autor, String editorial, int stock) {
            setCodigo(codigo);
            setNombre(nombre);
            setAutor(autor);
            setEditorial(editorial);
            setStock(stock);
            this.estado = (this.stock == 0) ? EstadoLibro.AGOTADO : EstadoLibro.DISPONIBLE;
            this.cliente =cliente;

    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if(codigo==null||!codigo.matches("^[A-Z]{3}\\d{3}$")){
            throw new IllegalArgumentException("El código debe contener 3 letras mayusculas y tres digitos (ej:TRD101).");
        }
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre==null || nombre.trim().isEmpty()||!nombre.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")){
            throw new IllegalArgumentException("El nombre no puede estar vacio y solo debe contener letras.");
        }
        this.nombre = nombre;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        if (autor==null || autor.trim().isEmpty()||!autor.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+$")){
            throw new IllegalArgumentException("El autor no puede estar vacio y solo debe contener letras.");
        }
        this.autor = autor;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        if (editorial==null || editorial.trim().isEmpty()){
            throw new IllegalArgumentException("La editorial no puede estar vacía.");
        }
        this.editorial = editorial;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock <0 || stock >10000)
            throw new IllegalArgumentException("El stock no puede ser menor a 0,y tampoco puede superar un total de 10000.");
        this.stock = stock;
        if(this.stock==0  && this.estado !=null){
            this.estado=EstadoLibro.AGOTADO;
        }
    }

    public EstadoLibro getEstado() {
        return estado;
    }

    public void setEstado(EstadoLibro estado) {
            if (estado==null){
                throw new IllegalArgumentException("EL estado no puede ser nulo.");
            }
        this.estado = estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
            if (cliente==null){
                throw new IllegalArgumentException("El cliente no puede ser nulo.");
            }
        this.cliente = cliente;
    }
}
