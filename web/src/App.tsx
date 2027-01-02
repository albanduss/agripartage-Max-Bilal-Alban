import { BrowserRouter, Route, Routes } from "react-router-dom";
import { Layout } from "./components/Layout";
import { DashboardPage } from "./features/dashboard/DashboardPage";
import { ModulePlaceholderPage } from "./components/ModulePlaceholderPage";

export function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<Layout />}>
          <Route index element={<DashboardPage />} />
          <Route
            path="adherents"
            element={
              <ModulePlaceholderPage
                title="Exploitations & Adhérents"
                issueNumber={24}
                description="Gestion des exploitations adhérentes (SIRET, parts sociales), ajout des associés et désignation du représentant légal."
                endpoints={[
                  "GET /api/exploitations",
                  "POST /api/exploitations",
                  "GET /api/exploitations/{id}/membres",
                  "POST /api/exploitations/{id}/membres",
                  "PUT /api/exploitations/{id}/representant/{agriculteurId}",
                ]}
              />
            }
          />
          <Route
            path="materiels"
            element={
              <ModulePlaceholderPage
                title="Parc Matériel, Catégories & Tarifs"
                issueNumber={25}
                description="Suivi des automoteurs et outils attelés, changement d'état, coût d'entretien annuel et grille des tarifs votés en AG."
                endpoints={[
                  "GET /api/materiels",
                  "GET /api/materiels/disponibles?debut=...&fin=...",
                  "POST /api/materiels/automoteurs",
                  "POST /api/materiels/outils-atteles",
                  "GET / POST /api/categories",
                ]}
              />
            }
          />
          <Route
            path="reservations"
            element={
              <ModulePlaceholderPage
                title="Planning & Réservations"
                issueNumber={26}
                description="Demandes, confirmations avec blocage automatique des chevauchements (409 Conflict) et annulations."
                endpoints={[
                  "GET /api/reservations",
                  "POST /api/reservations",
                  "PUT /api/reservations/{id}/confirmer",
                  "PUT /api/reservations/{id}/annuler",
                ]}
              />
            }
          />
          <Route
            path="bons-travail"
            element={
              <ModulePlaceholderPage
                title="Bons de travail"
                issueNumber={27}
                description="Saisie des usages réels (quantité, compteurs départ/retour, chauffeur salarié optionnel) et suivi des bons non facturés."
                endpoints={[
                  "GET /api/bons-travail?nonFactures=true",
                  "POST /api/bons-travail",
                  "GET /api/salaries",
                ]}
              />
            }
          />
          <Route
            path="atelier"
            element={
              <ModulePlaceholderPage
                title="Atelier & Stock Pièces"
                issueNumber={27}
                description="Fiches d'intervention préventive/panne/casse, consommation et réapprovisionnement des pièces détachées."
                endpoints={[
                  "GET / POST /api/interventions",
                  "POST /api/interventions/{id}/pieces",
                  "GET / POST /api/pieces",
                  "PUT /api/pieces/{id}/reapprovisionner",
                ]}
              />
            }
          />
          <Route
            path="factures"
            element={
              <ModulePlaceholderPage
                title="Facturation mensuelle"
                issueNumber={28}
                description="Génération mensuelle par exploitation, calcul HT/TVA 20 %/TTC avec franchises, export CSV et suivi des règlements."
                endpoints={[
                  "GET /api/factures",
                  "POST /api/factures/generer",
                  "GET /api/factures/export-csv",
                  "PUT /api/factures/{id}/payer",
                ]}
              />
            }
          />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
