interface ModulePlaceholderProps {
  title: string;
  issueNumber: number;
  description: string;
  endpoints: string[];
}

export function ModulePlaceholderPage({
  title,
  issueNumber,
  description,
  endpoints,
}: ModulePlaceholderProps) {
  return (
    <div className="space-y-4">
      <div className="flex items-center gap-3">
        <h2 className="text-2xl font-bold text-stone-800">{title}</h2>
        <span className="text-xs font-medium px-2.5 py-1 rounded-full bg-emerald-100 text-emerald-800">
          Issue #{issueNumber}
        </span>
      </div>
      <div className="bg-white rounded-xl border border-stone-200 p-6 space-y-4 shadow-xs">
        <p className="text-stone-600">{description}</p>
        <div>
          <h3 className="text-sm font-semibold text-stone-700 mb-2">Endpoints REST prêts à brancher :</h3>
          <ul className="space-y-1 text-xs font-mono text-stone-600">
            {endpoints.map((ep) => (
              <li key={ep} className="bg-stone-100 px-2.5 py-1.5 rounded">
                {ep}
              </li>
            ))}
          </ul>
        </div>
      </div>
    </div>
  );
}
