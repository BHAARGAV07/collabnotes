const Button = ({editor, label, onClick, active, disabled}) => <button type="button" onMouseDown={(event) => event.preventDefault()} onClick={onClick} disabled={disabled} className={`rounded px-2 py-1 text-xs ${active ? 'bg-cyan-500 text-slate-950' : 'bg-slate-800 text-slate-300 hover:bg-slate-700'} disabled:cursor-not-allowed disabled:opacity-40`} title={label}>{label}</button>;

function validUrl(value) {
  try { const url = new URL(value); return ['http:', 'https:'].includes(url.protocol) && Boolean(url.hostname); } catch { return false; }
}

export default function EditorToolbar({editor, editable}) {
  if (!editor) return null;
  const setLink = () => {
    const current = editor.getAttributes('link').href || '';
    const value = window.prompt('Enter an http(s) URL', current);
    if (value === null) return;
    if (!validUrl(value)) { window.alert('Please enter a valid http or https URL.'); return; }
    editor.chain().focus().extendMarkRange('link').setLink({href: value, target: '_blank'}).run();
  };
  return <div className="flex flex-wrap gap-1 border-b border-slate-800 p-3">
    <Button editor={editor} editable={editable} label="B" active={editor.isActive('bold')} onClick={() => editor.chain().focus().toggleBold().run()} disabled={!editable}/>
    <Button editor={editor} label="I" active={editor.isActive('italic')} onClick={() => editor.chain().focus().toggleItalic().run()} disabled={!editable}/>
    <Button editor={editor} label="U" active={editor.isActive('underline')} onClick={() => editor.chain().focus().toggleUnderline().run()} disabled={!editable}/>
    <Button editor={editor} label="S" active={editor.isActive('strike')} onClick={() => editor.chain().focus().toggleStrike().run()} disabled={!editable}/>
    <Button editor={editor} label="Code" active={editor.isActive('code')} onClick={() => editor.chain().focus().toggleCode().run()} disabled={!editable}/>
    {[1, 2, 3].map((level) => <Button key={level} editor={editor} label={`H${level}`} active={editor.isActive('heading', {level})} onClick={() => editor.chain().focus().toggleHeading({level}).run()} disabled={!editable}/>)}
    <Button editor={editor} label="• List" active={editor.isActive('bulletList')} onClick={() => editor.chain().focus().toggleBulletList().run()} disabled={!editable}/>
    <Button editor={editor} label="1. List" active={editor.isActive('orderedList')} onClick={() => editor.chain().focus().toggleOrderedList().run()} disabled={!editable}/>
    <Button editor={editor} label="Quote" active={editor.isActive('blockquote')} onClick={() => editor.chain().focus().toggleBlockquote().run()} disabled={!editable}/>
    <Button editor={editor} label="Code block" active={editor.isActive('codeBlock')} onClick={() => editor.chain().focus().toggleCodeBlock().run()} disabled={!editable}/>
    <Button editor={editor} label="Rule" onClick={() => editor.chain().focus().setHorizontalRule().run()} disabled={!editable}/>
    <Button editor={editor} label="Break" onClick={() => editor.chain().focus().setHardBreak().run()} disabled={!editable}/>
    <Button editor={editor} label="Link" active={editor.isActive('link')} onClick={setLink} disabled={!editable}/>
    <Button editor={editor} label="Unlink" onClick={() => editor.chain().focus().unsetLink().run()} disabled={!editable || !editor.isActive('link')}/>
    <Button editor={editor} label="Clear" onClick={() => editor.chain().focus().clearNodes().unsetAllMarks().run()} disabled={!editable}/>
    <span className="mx-1 border-l border-slate-700" />
    <Button editor={editor} label="Undo" onClick={() => editor.chain().focus().undo().run()} disabled={!editable || !editor.can().undo()}/>
    <Button editor={editor} label="Redo" onClick={() => editor.chain().focus().redo().run()} disabled={!editable || !editor.can().redo()}/>
  </div>;
}
