export default function PageTreeItem({page, children, expanded, onToggle, onSelect, selected, canEdit, onCreateChild, onRename, onDelete, onMove, onReorder}) {
  const hasChildren = children.length > 0;
  return <div className="text-sm">
    <div className={`group flex items-center gap-1 rounded-lg px-2 py-1 ${selected ? 'bg-cyan-950 text-cyan-200' : 'text-slate-300 hover:bg-slate-800'}`}>
      <button type="button" aria-label={expanded ? `Collapse ${page.title}` : `Expand ${page.title}`} onClick={() => hasChildren && onToggle(page.id)} className="w-5 text-slate-500">{hasChildren ? (expanded ? '▾' : '▸') : '·'}</button>
      <button type="button" onClick={() => onSelect(page.id)} className="min-w-0 flex-1 truncate text-left">{page.title}</button>
      {canEdit && <span className="hidden items-center gap-1 group-hover:flex"><button type="button" title="Create child page" onClick={() => onCreateChild(page.id)} className="text-xs text-cyan-300">+</button><button type="button" title="Rename page" onClick={() => onRename(page)} className="text-xs text-slate-400">✎</button><button type="button" title="Move page" onClick={() => onMove(page)} className="text-xs text-slate-400">↗</button><button type="button" title="Move page up" onClick={() => onReorder(page, 'up')} className="text-xs text-slate-400">↑</button><button type="button" title="Move page down" onClick={() => onReorder(page, 'down')} className="text-xs text-slate-400">↓</button><button type="button" title="Delete page and descendants" onClick={() => onDelete(page)} className="text-xs text-rose-300">×</button></span>}
    </div>
    {expanded && hasChildren && <div className="ml-4 border-l border-slate-800 pl-1">{children.map((child) => child)}</div>}
  </div>;
}
