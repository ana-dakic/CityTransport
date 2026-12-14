package gui;

/**
 * Pomoćna klasa koja čuva statistiku prodaje karata.
 */
public final class ReceiptStats {
    public final int soldCount;
    public final long totalIncome;

    /**
     * Kreira objekat sa statistikom prodaje.
     *
     * @param ticketsSold broj prodatih karata
     * @param totalIncome ukupan prihod
     */
    public ReceiptStats(int ticketsSold, long totalIncome) {
        this.soldCount = ticketsSold;
        this.totalIncome = totalIncome;
    }
}
