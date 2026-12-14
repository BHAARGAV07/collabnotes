import {forwardRef, useEffect, useImperativeHandle, useRef, useState} from 'react';
import {updatePageContent} from '../services/workspaceService';
import PageHeader from './PageHeader';
import RichTextEditor from './RichTextEditor';

const sameContent = (left, right) => JSON.stringify(left) === JSON.stringify(right);

const PageEditor = forwardRef(function PageEditor({workspaceId, page, canEdit, onSaved, onReload}, ref) {
  const [draft, setDraft] = useState(page.content);
  const [savedContent, setSavedContent] = useState(page.content);
  const [serverVersion, setServerVersion] = useState(page.version);
  const [status, setStatus] = useState('Saved');
  const [error, setError] = useState('');
  const draftRef = useRef(draft); const savedRef = useRef(savedContent); const versionRef = useRef(serverVersion);
  const timerRef = useRef(null); const requestRef = useRef(null); const sequenceRef = useRef(0); const activePageRef = useRef(page.id); const conflictRef = useRef(false);

  useEffect(() => {
    activePageRef.current = page.id; sequenceRef.current += 1; requestRef.current = null; clearTimeout(timerRef.current); conflictRef.current = false;
    setDraft(page.content); setSavedContent(page.content); setServerVersion(page.version); setStatus('Saved'); setError('');
    draftRef.current = page.content; savedRef.current = page.content; versionRef.current = page.version;
  }, [page.id, page.version]);

  const hasUnsaved = () => !sameContent(draftRef.current, savedRef.current) || Boolean(requestRef.current) || status === 'Saving…' || status === 'Save failed';
  const saveLatest = async () => {
    if (!canEdit || activePageRef.current !== page.id || conflictRef.current || sameContent(draftRef.current, savedRef.current)) return true;
    if (requestRef.current) return requestRef.current;
    const contentAtRequest = draftRef.current; const versionAtRequest = versionRef.current; const requestPageId = page.id; const sequence = ++sequenceRef.current;
    setStatus('Saving…'); setError('');
    const request = updatePageContent(workspaceId, requestPageId, {version: versionAtRequest, content: contentAtRequest}).then(({data}) => {
      if (activePageRef.current !== requestPageId || sequence !== sequenceRef.current) return false;
      savedRef.current = data.content; setSavedContent(data.content); versionRef.current = data.version; setServerVersion(data.version);
      if (sameContent(draftRef.current, contentAtRequest)) { setStatus('Saved'); onSaved?.(data); } else { setStatus('Saving…'); setTimeout(() => saveLatest(), 0); }
      return true;
    }).catch((requestError) => {
      if (activePageRef.current !== requestPageId || sequence !== sequenceRef.current) return false;
      if (requestError.response?.status === 409) { conflictRef.current = true; setStatus('Save failed'); setError('This page changed on the server. Reload it before saving again.'); }
      else { setStatus('Save failed'); setError(requestError.response?.data?.message || 'Unable to save the latest changes.'); }
      return false;
    }).finally(() => { if (sequence === sequenceRef.current) requestRef.current = null; });
    requestRef.current = request; return request;
  };
  const scheduleSave = () => { clearTimeout(timerRef.current); timerRef.current = setTimeout(() => saveLatest(), 800); };
  const onChange = (next) => { if (!canEdit) return; draftRef.current = next; setDraft(next); if (!sameContent(next, savedRef.current)) { if (!conflictRef.current) setStatus('Saving…'); scheduleSave(); } else { setStatus('Saved'); } };
  const flushPendingSave = async () => { clearTimeout(timerRef.current); if (conflictRef.current) return false; if (requestRef.current) { const result = await requestRef.current; if (!result) return false; } if (!sameContent(draftRef.current, savedRef.current)) return Boolean(await saveLatest()); return true; };
  useImperativeHandle(ref, () => ({flushPendingSave, hasUnsavedChanges: hasUnsaved}));
  useEffect(() => () => clearTimeout(timerRef.current), [page.id]);
  useEffect(() => { const warn = (event) => { if (hasUnsaved()) { event.preventDefault(); event.returnValue = ''; } }; window.addEventListener('beforeunload', warn); return () => window.removeEventListener('beforeunload', warn); }, [page.id, status]);
  return <section><PageHeader page={{...page, version: serverVersion}} canEdit={canEdit}/><RichTextEditor key={page.id} content={draft} editable={canEdit} onChange={onChange}/><div className="mt-3 flex flex-wrap items-center justify-end gap-3"><span className={`text-sm ${status === 'Save failed' ? 'text-rose-300' : 'text-slate-400'}`}>{status}</span>{error && <span className="text-sm text-rose-300">{error}</span>}{conflictRef.current && <button type="button" onClick={() => onReload?.(page.id)} className="rounded-lg border border-rose-800 px-3 py-1 text-xs text-rose-200">Reload server version</button>}</div></section>;
});

export default PageEditor;
