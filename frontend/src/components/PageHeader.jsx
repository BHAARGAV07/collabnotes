export default function PageHeader({page, canEdit}) {
  return <div className="mb-4 flex flex-wrap items-center justify-between gap-3"><div><h2 className="text-2xl font-bold">{page.title}</h2><p className="mt-1 text-xs text-slate-500">Version {page.version} · {canEdit ? 'You can edit this page' : 'Read-only access'}</p></div></div>;
}
