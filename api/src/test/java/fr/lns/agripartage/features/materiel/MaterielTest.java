package fr.lns.agripartage.features.materiel;

import fr.lns.agripartage.features.materiel.model.Automoteur;
import fr.lns.agripartage.features.materiel.model.OutilAttele;
import fr.lns.agripartage.model.enums.EtatMateriel;

import fr.lns.agripartage.features.adherents.model.Agriculteur;
import fr.lns.agripartage.features.materiel.model.CategorieMateriel;
import fr.lns.agripartage.model.enums.UniteFacturation;
import fr.lns.agripartage.features.adherents.model.Exploitation;
import fr.lns.agripartage.model.enums.FormeJuridique;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

class MaterielTest {

    @Test
    void creerCategorieTarifsEtDeuxFamillesDeMateriel() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC des Trois Chênes", FormeJuridique.GAEC, "Les Chênes", "87500", "Coussac-Bonneval", LocalDate.of(2020, 1, 1), 15);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j.peyrat@cuma.fr", gaec);

        CategorieMateriel moissonneuseCat = new CategorieMateriel("Moissonneuse", UniteFacturation.HECTARE);
        moissonneuseCat.definirTarif(2025, new BigDecimal("132.00"));
        moissonneuseCat.definirTarif(2026, new BigDecimal("138.00"));

        Automoteur moi01 = new Automoteur(
                "MOI-01", "Moissonneuse New Holland CX5.80", "New Holland", "CX5.80",
                LocalDate.of(2022, 5, 10), new BigDecimal("185000.00"),
                moissonneuseCat, jean, 258, new BigDecimal("2314.5"), "GH-123-AB"
        );

        CategorieMateriel charrueCat = new CategorieMateriel("Charrue 4 corps", UniteFacturation.HECTARE);
        OutilAttele cha01 = new OutilAttele(
                "CHA-01", "Charrue Kuhn Multi-Master 4 corps", "Kuhn", "Multi-Master",
                LocalDate.of(2021, 9, 15), new BigDecimal("18500.00"),
                charrueCat, jean, new BigDecimal("1.80"), 110
        );

        assertThat(moissonneuseCat.getTarifPourAnnee(2025)).isEqualByComparingTo("132.00");
        assertThat(moissonneuseCat.getTarifPourAnnee(2026)).isEqualByComparingTo("138.00");
        assertThat(moi01.isDisponible()).isTrue();
        assertThat(cha01.getTypeMateriel()).isEqualTo("OUTIL_ATTELE");

        moi01.mettreAJourCompteur(new BigDecimal("2323.0"));
        assertThat(moi01.getCompteurHoraire()).isEqualByComparingTo("2323.0");
    }

    @Test
    void refuseTarifDoublonMemeAnneeEtChangementEtatApresReforme() {
        Exploitation gaec = new Exploitation("81234567800019", "GAEC A", FormeJuridique.GAEC, "Rue A", "87500", "Coussac", LocalDate.of(2020, 1, 1), 10);
        Agriculteur jean = new Agriculteur("Peyrat", "Jean", "0600000001", "j@cuma.fr", gaec);
        CategorieMateriel cat = new CategorieMateriel("Télescopique", UniteFacturation.HEURE);
        cat.definirTarif(2026, new BigDecimal("23.00"));

        assertThatIllegalStateException().isThrownBy(() -> cat.definirTarif(2026, new BigDecimal("24.00")));
        assertThatIllegalStateException().isThrownBy(() -> cat.getTarifPourAnnee(2024));

        Automoteur tel02 = new Automoteur(
                "TEL-02", "Télescopique Manitou MLT 635", "Manitou", "MLT 635",
                LocalDate.of(2021, 3, 1), new BigDecimal("72000.00"),
                cat, jean, 130, new BigDecimal("1200.0"), null
        );
        tel02.changerEtat(EtatMateriel.REFORME);
        assertThatIllegalStateException().isThrownBy(() -> tel02.changerEtat(EtatMateriel.DISPONIBLE));
        assertThatIllegalArgumentException().isThrownBy(() -> tel02.mettreAJourCompteur(new BigDecimal("1100.0")));
    }
}
