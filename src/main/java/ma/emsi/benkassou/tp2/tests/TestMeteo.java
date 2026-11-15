package ma.emsi.benkassou.tp2.tests;

public class TestMeteo {
    public static void main(String[] args) {
        MeteoTool meteo = new MeteoTool();
        boolean pluie = meteo.isPluiePrevue(48.85, 2.35, 0, 3);
        System.out.println("Pluie prévue à Paris dans les trois jours : " + pluie);
    }
}
