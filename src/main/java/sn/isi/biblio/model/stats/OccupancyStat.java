package sn.isi.biblio.model.stats;

public record OccupancyStat(int totalTitles, int totalCopies, int availableCopies, int borrowedCopies, double occupancyRate) {
}
