package uabc.inc.knn;

/**
 *
 * @author alexm
 */
public class Objeto {

    private final String[] atributos;

    public Objeto(String[] atributos) {
        this.atributos = atributos;
    }

    public String[] getAtributos() {
        return atributos;
    }

    public void mostrarAtributos() {
        for (String atributo : atributos) {
            System.out.print(atributo + " ");
        }
        System.out.println();
    }
}
