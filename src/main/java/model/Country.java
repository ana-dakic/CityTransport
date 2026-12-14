package model;

/**
 * Država modelovana kao matrica gradova (n x m).
 * Svaki element matrice je jedan City koji ima autobusku i željezničku stanicu.
 */
public class Country {

    private final City[][] cities;
    private final int n;
    private final int m;

    /**
     * Kreira državu i inicijalizuje matricu gradova dimenzija n x m.
     * @param n broj redova
     * @param m broj kolona
     */
    public Country(int n, int m) {
        this.n = n;
        this.m = m;
        this.cities = new City[n][m];
        for(int x=0; x<n; x++) {
            for(int y=0; y<m; y++) {
                cities[x][y] = new City(x,y);
            }
        }
    }

    /** @return broj redova (n) */
    public int getN() {
        return n;
    }

    /** @return broj kolona (m) */
    public int getM() {
        return m;
    }

    /**
     * Dohvata grad po koordinatama.
     * @param x red
     * @param y kolona
     * @return City ako je u opsegu, inače null
     */
    public City getCity(int x, int y) {
        if(x<0 || x>=n || y<0 || y>=m) {
            return null;
        }
        return cities[x][y];
    }
}
