package mg.association.logement.enums;

public enum TypeChambre {
    BATIMENT_DEMI(4),
    BATIMENT_COMPLETE(8),
    PREFAT_PORT1(4),
    PREFAT_PORT2(4),
    PREFAT_PORT3(4),
    AIGLE_PORT4(2),
    AIGLE_PORT5(2),
    PIGEON(1),
    // Types historiques conservés pour lire les anciennes données.
    PREFAT_BAS(12),
    AIGLE(2);

    private final int capacite;

    TypeChambre(int capacite) { this.capacite = capacite; }

    public int getCapacite() { return capacite; }
}
