package uabc.inc.knn;

public class Distancia {

    private double valor;
    private String clase;
    private String[] atributos;

    public Distancia(double valor, String clase, String[] atributos) {
        this.valor = valor;
        this.clase = clase;
        this.atributos = atributos;
    }

    public double getValor() {
        return valor;
    }

    public String getClase() {
        return clase;
    }

    public String[] getAtributos() {
        return atributos;
    }
}
