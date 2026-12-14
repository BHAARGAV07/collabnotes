import {useMemo, useState} from 'react';
import PageTreeItem from './PageTreeItem';

export default function PageTree({pages, selectedPageId, canEdit, onSelect, onCreateChild, onRename, onDelete, onMove, onReorder}) {
  const [expanded, setExpanded] = useState(() => new Set(pages.filter((page) => pages.some((child) => child.parentId === page.id)).map((page) => page.id)));
  const childrenByParent = useMemo(() => pages.reduce((map, page) => { const key = page.parentId || '__root__'; (map[key] ||= []).push(page); return map; }, {}), [pages]);
  const render = (page) => <PageTreeItem key={page.id} page={page} children={(childrenByParent[page.id] || []).map(render)} expanded={expanded.has(page.id)} selected={selectedPageId === page.id} canEdit={canEdit} onToggle={(id) => setExpanded((current) => { const next = new Set(current); next.has(id) ? next.delete(id) : next.add(id); return next; })} onSelect={onSelect} onCreateChild={onCreateChild} onRename={onRename} onDelete={onDelete} onMove={onMove} onReorder={onReorder}/>;
  return <div className="space-y-1">{(childrenByParent.__root__ || []).map(render)}</div>;
}
