import { NavLink, Outlet } from "react-router-dom";
import {
  LayoutDashboard,
  Users,
  Tractor,
  CalendarDays,
  ClipboardList,
  Wrench,
  FileText,
  Sprout,
} from "lucide-react";

const navItems = [
  { to: "/", label: "Tableau de bord", icon: LayoutDashboard, end: true },
  { to: "/adherents", label: "Adhérents", icon: Users },
  { to: "/materiels", label: "Matériels & Tarifs", icon: Tractor },
  { to: "/reservations", label: "Réservations", icon: CalendarDays },
  { to: "/bons-travail", label: "Bons de travail", icon: ClipboardList },
  { to: "/atelier", label: "Atelier & Pièces", icon: Wrench },
  { to: "/factures", label: "Facturation", icon: FileText },
];

export function Layout() {
  return (
    <div className="min-h-screen flex flex-col md:flex-row bg-stone-50">
      <aside className="w-full md:w-64 bg-emerald-900 text-emerald-50 flex flex-col shrink-0">
        <div className="px-5 py-5 border-b border-emerald-800 flex items-center gap-3">
          <div className="p-2 rounded-lg bg-emerald-700/70">
            <Sprout className="w-6 h-6 text-emerald-200" />
          </div>
          <div>
            <h1 className="font-bold text-lg leading-tight tracking-tight">AgriPartage</h1>
            <p className="text-xs text-emerald-300">CUMA du Haut-Limousin</p>
          </div>
        </div>

        <nav className="flex-1 px-3 py-4 flex md:flex-col gap-1 overflow-x-auto">
          {navItems.map(({ to, label, icon: Icon, end }) => (
            <NavLink
              key={to}
              to={to}
              end={end}
              className={({ isActive }) =>
                `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition-colors whitespace-nowrap ${
                  isActive
                    ? "bg-emerald-700 text-white shadow-sm"
                    : "text-emerald-100/85 hover:bg-emerald-800/70 hover:text-white"
                }`
              }
            >
              <Icon className="w-4 h-4 shrink-0" />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>

        <div className="hidden md:block px-5 py-3 border-t border-emerald-800 text-xs text-emerald-300/80">
          Limousin Numérique Services
        </div>
      </aside>

      <main className="flex-1 p-6 md:p-8 max-w-7xl w-full mx-auto">
        <Outlet />
      </main>
    </div>
  );
}
