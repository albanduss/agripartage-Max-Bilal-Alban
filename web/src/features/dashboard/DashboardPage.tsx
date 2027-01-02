import { useEffect, useState } from "react";
import { apiFetch } from "../../lib/client";
import type { DashboardDTO } from "../../types/api";
import { AlertTriangle, CheckCircle2, Clock, Euro, Tractor, Users, Wrench } from "lucide-react";

function formatEuro(val: number): string {
  return new Intl.NumberFormat("fr-FR", { style: "currency", currency: "EUR" }).format(val ?? 0);
}

export function DashboardPage() {
  const [data, setData] = useState<DashboardDTO | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    apiFetch<DashboardDTO>("/api/dashboard?seuilStockBas=5")
      .then(setData)
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : "Impossible de joindre l'API AgriPartage.");
      })
      .finally(() => setLoading(false));
  }, []);

  if (loading) {
    return (
      <div className="space-y-4">
        <h2 className="text-2xl font-bold text-stone-800">Tableau de bord</h2>
        <div className="bg-white rounded-xl border border-stone-200 p-8 text-stone-500">
          Chargement des indicateurs depuis l'API...
        </div>
      </div>
    );
  }

  if (error || !data) {
    return (
      <div className="space-y-4">
        <h2 className="text-2xl font-bold text-stone-800">Tableau de bord</h2>
        <div className="bg-amber-50 border border-amber-200 rounded-xl p-5 text-amber-900 flex items-start gap-3">
          <AlertTriangle className="w-5 h-5 shrink-0 mt-0.5 text-amber-600" />
          <div>
            <p className="font-semibold">Backend non joignable ({error})</p>
            <p className="text-sm mt-1 text-amber-800">
              Vérifiez que Spring Boot tourne bien sur <code className="bg-amber-100 px-1 rounded">http://localhost:8080</code>.
            </p>
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="text-2xl font-bold text-stone-800">Tableau de bord — CUMA du Haut-Limousin</h2>
        <p className="text-sm text-stone-500 mt-1">
          Données en direct depuis <code className="bg-stone-100 px-1.5 py-0.5 rounded">GET /api/dashboard</code>
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div className="bg-white rounded-xl border border-stone-200 p-5 shadow-xs">
          <div className="flex items-center justify-between text-stone-500 text-sm">
            <span>Adhérents & Salariés</span>
            <Users className="w-4 h-4 text-emerald-700" />
          </div>
          <p className="text-2xl font-bold mt-2 text-stone-900">{data.nbExploitations} exploitations</p>
          <p className="text-xs text-stone-500 mt-1">
            {data.nbAgriculteurs} agriculteurs · {data.nbSalaries} salariés
          </p>
        </div>

        <div className="bg-white rounded-xl border border-stone-200 p-5 shadow-xs">
          <div className="flex items-center justify-between text-stone-500 text-sm">
            <span>Parc matériel</span>
            <Tractor className="w-4 h-4 text-emerald-700" />
          </div>
          <p className="text-2xl font-bold mt-2 text-stone-900">{data.nbMaterielsTotal} matériels</p>
          <p className="text-xs text-stone-500 mt-1">
            {data.nbMaterielsDisponibles} dispo · {data.nbMaterielsEnPanne} en panne · {data.nbMaterielsEnRevision} révision
          </p>
        </div>

        <div className="bg-white rounded-xl border border-stone-200 p-5 shadow-xs">
          <div className="flex items-center justify-between text-stone-500 text-sm">
            <span>Activité</span>
            <Clock className="w-4 h-4 text-emerald-700" />
          </div>
          <p className="text-2xl font-bold mt-2 text-stone-900">{data.nbReservationsConfirmees} confirmées</p>
          <p className="text-xs text-stone-500 mt-1">
            {data.nbReservationsDemandees} en attente · {data.nbBonsNonFactures} bons à facturer
          </p>
        </div>

        <div className="bg-white rounded-xl border border-stone-200 p-5 shadow-xs">
          <div className="flex items-center justify-between text-stone-500 text-sm">
            <span>Facturation TTC</span>
            <Euro className="w-4 h-4 text-emerald-700" />
          </div>
          <p className="text-2xl font-bold mt-2 text-stone-900">{formatEuro(data.montantTotalFactureTTC)}</p>
          <p className="text-xs text-stone-500 mt-1">
            Impayés : {formatEuro(data.montantImpayeTTC)} ({data.nbFacturesPayees} payée(s))
          </p>
        </div>
      </div>

      <div className="bg-white rounded-xl border border-stone-200 p-5 shadow-xs">
        <div className="flex items-center gap-2 mb-3">
          <Wrench className="w-4 h-4 text-emerald-700" />
          <h3 className="font-semibold text-stone-800">
            Pièces en stock bas (≤ {data.seuilStockBas} unités)
          </h3>
        </div>
        {data.piecesStockBas.length === 0 ? (
          <p className="text-sm text-emerald-700 flex items-center gap-2">
            <CheckCircle2 className="w-4 h-4" /> Aucune rupture ou alerte de stock.
          </p>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm text-left">
              <thead className="text-xs uppercase text-stone-500 border-b border-stone-200">
                <tr>
                  <th className="py-2 pr-4">Référence</th>
                  <th className="py-2 pr-4">Désignation</th>
                  <th className="py-2 pr-4">Prix HT</th>
                  <th className="py-2">Stock</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-stone-100">
                {data.piecesStockBas.map((p) => (
                  <tr key={p.id}>
                    <td className="py-2 pr-4 font-mono text-xs">{p.referenceFournisseur}</td>
                    <td className="py-2 pr-4">{p.libellePiece}</td>
                    <td className="py-2 pr-4">{formatEuro(p.prixUnitairePiece)}</td>
                    <td className="py-2 font-semibold text-amber-700">{p.quantiteStock}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
